package com.example.instrumentservice.exception;

/**
 * Thrown when a request cannot be fulfilled due to invalid input from the client.
 */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}