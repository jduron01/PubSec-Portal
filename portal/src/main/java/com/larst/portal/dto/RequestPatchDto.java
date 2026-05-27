package com.larst.portal.dto;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonProperty;

public class RequestPatchDto {

    @JsonProperty("category")
    private String category;

    @JsonProperty("subject")
    private String subject;

    @JsonProperty("description")
    private String description;

    @JsonProperty("status")
    private String status;

    @JsonProperty("priority")
    private Short priority;

    @JsonProperty("resolved_at")
    private Instant resolvedAt;

    public RequestPatchDto() {
        
    }

    public RequestPatchDto(String category, String subject, String description, String status, Short priority, Instant resolvedAt) {
        this.category = category;
        this.subject = subject;
        this.description = description;
        this.status = status;
        this.priority = priority;
        this.resolvedAt = resolvedAt;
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

    public Short getPriority() {
        return priority;
    }

    public Instant getResolvedAt() {
        return resolvedAt;
    }

}
