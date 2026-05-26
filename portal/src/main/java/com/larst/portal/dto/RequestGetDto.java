package com.larst.portal.dto;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonProperty;

public class RequestGetDto {

    @JsonProperty("reference_number")
    private String referenceNumber;

    @JsonProperty("category")
    private String category;

    @JsonProperty("subject")
    private String subject;

    @JsonProperty("description")
    private String description;

    @JsonProperty("status")
    private String status;

    @JsonProperty("priority")
    private short priority;

    @JsonProperty("submitted_at")
    private Instant submittedAt;

    public RequestGetDto() {
        
    }

    public RequestGetDto(String referenceNumber, String category, String subject, String description, String status, short priority, Instant submittedAt) {
        this.referenceNumber = referenceNumber;
        this.category = category;
        this.subject = subject;
        this.description = description;
        this.status = status;
        this.priority = priority;
        this.submittedAt = submittedAt;
    }

    public String getReferenceNumber() {
        return referenceNumber;
    }

    public String getCategory() {
        return category;
    }

    public String getSubject() {
        return subject;
    }

    public String getDescription() {
        return description;
    }

    public String getStatus() {
        return status;
    }

    public short getPriority() {
        return priority;
    }

    public Instant getSubmittedAt() {
        return submittedAt;
    }

}
