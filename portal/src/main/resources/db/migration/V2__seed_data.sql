-- =============================================================
-- SEED DATA — local dev only, do not run in staging or prod
-- =============================================================

INSERT INTO users (email, password_hash, full_name, role) VALUES
    ('admin@lacity.gov',    '$2a$12$placeholder_admin_hash',    'System Admin',     'ADMIN'),
    ('jsmith@lacity.gov',   '$2a$12$placeholder_staff_hash',    'Jane Smith',       'STAFF'),
    ('resident1@gmail.com', '$2a$12$placeholder_resident_hash', 'Carlos Ramirez',   'RESIDENT');

INSERT INTO requests (reference_number, resident_id, category, subject, description, status) VALUES
    ('REQ-2024-00001', 3, 'TAX_INQUIRY',     'Question about my 2023 business tax bill',      'I received a bill that seems higher than last year. Can someone explain the increase?', 'SUBMITTED'),
    ('REQ-2024-00002', 3, 'PAYMENT_DISPUTE', 'I was charged twice for my renewal fee',         'My bank statement shows two charges of $150 on the same date.', 'IN_REVIEW');

UPDATE requests SET assigned_staff_id = 2 WHERE reference_number = 'REQ-2024-00002';
