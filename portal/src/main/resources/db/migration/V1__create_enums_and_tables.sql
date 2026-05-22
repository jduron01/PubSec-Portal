-- =============================================================
-- LARST — LA Resident Service Tracker
-- Database Schema v1.0
-- Prepared by: DBA
-- Target: PostgreSQL 15+
-- Notes:
--   - All tables use BIGSERIAL primary keys. Do not use INT.
--   - All timestamps are TIMESTAMPTZ (timezone-aware). Store in UTC.
--   - Do not hard-delete rows from requests or status_history.
--     Use the is_deleted flag on requests for soft deletes.
--   - Enums are defined as Postgres types. If you need to add a
--     value to an enum, come to me — don't alter it yourself.
--   - Wire your JPA entities to these exact table/column names.
-- =============================================================


-- =============================================================
-- ENUMS
-- =============================================================

CREATE TYPE user_role AS ENUM (
    'RESIDENT',   -- public-facing user submitting requests
    'STAFF',      -- city staff who review and action requests
    'ADMIN'       -- system administrator
);

CREATE TYPE request_category AS ENUM (
    'TAX_INQUIRY',
    'PERMIT_APPLICATION',
    'BUSINESS_REGISTRATION',
    'PAYMENT_DISPUTE',
    'GENERAL_INQUIRY'
);

CREATE TYPE request_status AS ENUM (
    'SUBMITTED',    -- resident submitted, not yet reviewed
    'IN_REVIEW',    -- staff has opened and is reviewing
    'PENDING_INFO', -- staff needs more info from resident
    'RESOLVED',     -- fully resolved
    'CLOSED'        -- closed without resolution (e.g. duplicate)
);


-- =============================================================
-- TABLE: users
-- Stores both residents and city staff accounts.
-- =============================================================

CREATE TABLE users (
    id                  BIGSERIAL PRIMARY KEY,
    email               VARCHAR(255)    NOT NULL UNIQUE,
    password_hash       VARCHAR(255)    NOT NULL,           -- bcrypt hash, never plaintext
    full_name           VARCHAR(255)    NOT NULL,
    phone_number        VARCHAR(20),
    role                user_role       NOT NULL DEFAULT 'RESIDENT',
    is_active           BOOLEAN         NOT NULL DEFAULT TRUE,
    created_at          TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ     NOT NULL DEFAULT NOW()
);

-- Residents will frequently be looked up by email at login
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_role  ON users(role);


-- =============================================================
-- TABLE: requests
-- Core table. One row per service request submitted by a resident.
-- =============================================================

CREATE TABLE requests (
    id                  BIGSERIAL PRIMARY KEY,
    reference_number    VARCHAR(20)     NOT NULL UNIQUE,    -- human-readable ID e.g. REQ-2024-00001
    resident_id         BIGINT          NOT NULL REFERENCES users(id),
    assigned_staff_id   BIGINT          REFERENCES users(id),  -- nullable until assigned
    category            request_category NOT NULL,
    subject             VARCHAR(255)    NOT NULL,
    description         TEXT            NOT NULL,
    status              request_status  NOT NULL DEFAULT 'SUBMITTED',
    priority            SMALLINT        NOT NULL DEFAULT 2   -- 1=High 2=Normal 3=Low
                            CHECK (priority BETWEEN 1 AND 3),
    is_deleted          BOOLEAN         NOT NULL DEFAULT FALSE,
    submitted_at        TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    resolved_at         TIMESTAMPTZ     -- null until status = RESOLVED or CLOSED
);

-- Staff dashboard will filter heavily by status and assigned_staff_id
CREATE INDEX idx_requests_resident_id       ON requests(resident_id);
CREATE INDEX idx_requests_assigned_staff_id ON requests(assigned_staff_id);
CREATE INDEX idx_requests_status            ON requests(status);
CREATE INDEX idx_requests_submitted_at      ON requests(submitted_at DESC);

-- Composite: staff filtering their own queue by status
CREATE INDEX idx_requests_staff_status ON requests(assigned_staff_id, status)
    WHERE is_deleted = FALSE;


-- =============================================================
-- TABLE: status_history
-- Immutable audit log. Every status change on a request is
-- recorded here. Never update or delete rows from this table.
-- =============================================================

CREATE TABLE status_history (
    id                  BIGSERIAL PRIMARY KEY,
    request_id          BIGINT          NOT NULL REFERENCES requests(id),
    changed_by_id       BIGINT          NOT NULL REFERENCES users(id),
    old_status          request_status,                     -- null on first insert
    new_status          request_status  NOT NULL,
    note                TEXT,                               -- optional staff note on the transition
    changed_at          TIMESTAMPTZ     NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_status_history_request_id ON status_history(request_id);


-- =============================================================
-- TABLE: attachments
-- Files uploaded by residents or staff against a request.
-- Actual file bytes live in S3 — this table stores the metadata only.
-- =============================================================

CREATE TABLE attachments (
    id                  BIGSERIAL PRIMARY KEY,
    request_id          BIGINT          NOT NULL REFERENCES requests(id),
    uploaded_by_id      BIGINT          NOT NULL REFERENCES users(id),
    file_name           VARCHAR(255)    NOT NULL,           -- original filename from the upload
    s3_key              VARCHAR(500)    NOT NULL UNIQUE,    -- S3 object key, e.g. attachments/2024/req-001/doc.pdf
    mime_type           VARCHAR(100)    NOT NULL,
    file_size_bytes     BIGINT          NOT NULL,
    uploaded_at         TIMESTAMPTZ     NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_attachments_request_id ON attachments(request_id);


-- =============================================================
-- TABLE: comments
-- Internal notes between staff, or staff replies to residents.
-- is_internal = TRUE means resident cannot see the comment.
-- =============================================================

CREATE TABLE comments (
    id                  BIGSERIAL PRIMARY KEY,
    request_id          BIGINT          NOT NULL REFERENCES requests(id),
    author_id           BIGINT          NOT NULL REFERENCES users(id),
    body                TEXT            NOT NULL,
    is_internal         BOOLEAN         NOT NULL DEFAULT FALSE,
    created_at          TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ     NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_comments_request_id ON comments(request_id);


-- =============================================================
-- TRIGGER: auto-update updated_at on users and requests
-- You don't need to set updated_at in your Java code — the DB
-- handles it. Just make sure your JPA mappings are insertable=true,
-- updatable=false for created_at, and let the DB own updated_at.
-- =============================================================

CREATE OR REPLACE FUNCTION set_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_users_updated_at
    BEFORE UPDATE ON users
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

CREATE TRIGGER trg_requests_updated_at
    BEFORE UPDATE ON requests
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();


-- =============================================================
-- TRIGGER: auto-insert into status_history on request status change
-- Whenever a request's status column changes, this fires and logs it.
-- You don't need to write a separate INSERT in your service layer.
-- =============================================================

CREATE OR REPLACE FUNCTION log_status_change()
RETURNS TRIGGER AS $$
BEGIN
    IF OLD.status IS DISTINCT FROM NEW.status THEN
        INSERT INTO status_history (request_id, changed_by_id, old_status, new_status)
        VALUES (NEW.id, NEW.assigned_staff_id, OLD.status, NEW.status);
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_requests_status_history
    AFTER UPDATE ON requests
    FOR EACH ROW EXECUTE FUNCTION log_status_change();
