package com.kson.rental.exceptions;

/**
 * Kastas när en ändring krockar med befintliga data, t.ex. ett upptaget användarnamn.
 * Översätts till ProblemDetail av {@link GlobalExceptionHandler}.
 */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
