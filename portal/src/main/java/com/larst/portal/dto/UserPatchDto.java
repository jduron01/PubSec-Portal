package com.larst.portal.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public class UserPatchDto {

    @Email
    @JsonProperty("email")
    private String email;

    @Size(min = 8, max = 64)
    @JsonProperty("password")
    private String password;

    @JsonProperty("full_name")
    private String fullName;

    @Size(min = 10, max = 15)
    @JsonProperty("phone_number")
    private String phoneNumber;

    @JsonProperty("role")
    private String role;

    public UserPatchDto() {

    }

    public UserPatchDto(String email, String password, String fullName, String phoneNumber, String role) {
        this.email = email;
        this.password = password;
        this.fullName = fullName;
        this.phoneNumber = phoneNumber;
        this.role = role;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getFullName() {
        return fullName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getRole() {
        return role;
    }

}
