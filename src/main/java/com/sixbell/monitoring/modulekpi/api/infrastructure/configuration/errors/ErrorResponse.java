package com.sixbell.monitoring.modulekpi.api.infrastructure.configuration.errors;

import java.time.LocalDateTime;

/**
 * Represents an error response with essential details about the error.
 * This record is used to standardize error responses sent to clients,
 * including an HTTP status code, a title describing the error, the path of the request,
 * and a timestamp of when the error occurred.
 *
 * @param status    the HTTP status code associated with the error.
 * @param title     a brief description of the error.
 * @param path      the path or endpoint where the error occurred.
 * @param timestamp the date and time when the error occurred.
 */
public record ErrorResponse(int status, String title, String path, LocalDateTime timestamp) {

    /**
     * Constructs an {@code ErrorResponse} with the specified status, title, and path.
     * Automatically sets the {@code timestamp} to the current date and time.
     *
     * @param status the HTTP status code associated with the error.
     * @param title  a brief description of the error.
     * @param path   the path or endpoint where the error occurred.
     */
    public ErrorResponse(int status, String title, String path) {
        this(status, title, path, LocalDateTime.now());
    }
}