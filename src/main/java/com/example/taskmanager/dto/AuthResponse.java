package com.example.taskmanager.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for authentication responses.
 * Contains the JWT tokens and user details sent to the client upon successful login or registration.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    /**
     * The JWT access token used for authenticating subsequent API requests.
     * It is short-lived.
     */
    @JsonProperty("access_token")
    private String accessToken;

    /**
     * The JWT refresh token used to obtain a new access token once the current one expires.
     * It is long-lived.
     */
    @JsonProperty("refresh_token")
    private String refreshToken;

    /**
     * The details of the authenticated user.
     * This is represented by a UserDTO to avoid exposing sensitive information.
     */
    @JsonProperty("user")
    private UserDTO user;
}