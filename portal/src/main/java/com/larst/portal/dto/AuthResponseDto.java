package com.larst.portal.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class AuthResponseDto {

    @JsonProperty("token")
    private String token;

    @JsonProperty("user")
    private UserGetDto user;

    public AuthResponseDto(String token, UserGetDto user) {
        this.token = token;
        this.user = user;
    }

    public String getToken() {
        return token;
    }

    public UserGetDto getUser() {
        return user;
    }

}
