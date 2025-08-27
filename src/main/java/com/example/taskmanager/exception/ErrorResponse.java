package com.example.taskmanager.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * A standardized DTO for sending error responses to the client.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL) // Omit null fields from the JSON response
public class ErrorResponse {

    /**
     * The timestamp when the error occurred.
     */
    private LocalDateTime timestamp;

    /**
     * The HTTP status code.
     */
    private int status;

    /**
     * The HTTP error phrase (e.g., "Not Found", "Bad Request").
     */
    private String error;

    /**
     * A developer-friendly message describing the error.
     */
    private String message;

    /**
     * The path of the API endpoint that was called.
     */
    private String path;

    /**
     * A map of specific validation errors (field -> message).
     * This is only included for validation failures.
     */
    private Map<String, String> details;
}