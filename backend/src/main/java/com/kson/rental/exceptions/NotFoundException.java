package com.kson.rental.exceptions;

/**
 * Kastas när en efterfrågad resurs inte finns.
 * Översätts till ProblemDetail av {@link GlobalExceptionHandler}.
 */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
