package com.example.instrumentservice.exception;

/**
 * Thrown when a requested entity cannot be found. Using a custom exception
 * instead of {@link java.lang.IllegalArgumentException} allows the global
 * exception handler to map not‑found situations to appropriate HTTP status codes.
 */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}