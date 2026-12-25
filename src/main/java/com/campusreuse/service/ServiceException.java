package com.campusreuse.service;

/**
 * Typed domain/validation/authorization exception carrying an appropriate HTTP status code.
 */
public class ServiceException extends RuntimeException {
    private final int statusCode;

    public ServiceException(int statusCode, String message) {
        super(message);
        this.statusCode = statusCode;
    }

    public int getStatusCode() {
        return statusCode;
    }
}
