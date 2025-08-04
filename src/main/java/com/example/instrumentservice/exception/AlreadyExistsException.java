package com.example.instrumentservice.exception;

/**
 * Thrown when attempting to create a resource that already exists.
 */
public class AlreadyExistsException extends RuntimeException {
    public AlreadyExistsException(String message) {
        super(message);
    }
}