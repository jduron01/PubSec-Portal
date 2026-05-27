package com.larst.portal.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;

public class RequestPostDto {

    @NotBlank
    @JsonProperty("category")
    private String category;

    @NotBlank
    @JsonProperty("subject")
    private String subject;

    @NotBlank
    @JsonProperty("description")
    private String description;

    public RequestPostDto() {
        
    }

    public RequestPostDto(String category, String subject, String description) {
        this.category = category;
        this.subject = subject;
        this.description = description;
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

}
