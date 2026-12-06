package com.example.demo;

/** Unchecked wrapper for database errors, turned into HTTP 500 by the controllers. */
public class RepositoryException extends RuntimeException {
    public RepositoryException(String message, Throwable cause) {
        super(message, cause);
    }
}
