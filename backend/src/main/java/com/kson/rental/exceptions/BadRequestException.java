package com.kson.rental.exceptions;

/**
 * Kastas när en begäran är ogiltig av ett skäl som Bean Validation inte fångar.
 * Översätts till ProblemDetail av {@link GlobalExceptionHandler}.
 */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
