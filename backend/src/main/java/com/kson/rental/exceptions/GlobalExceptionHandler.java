package com.kson.rental.exceptions;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.lang.Nullable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.http.ResponseEntity;

import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

/**
 * Gemensam felhantering för alla controllers. Alla fel returneras som ProblemDetail (RFC 7807,
 * Content-Type application/problem+json).
 *
 * Basklassen ResponseEntityExceptionHandler ger redan ProblemDetail för Spring MVC:s egna fel
 * (felaktig JSON, saknade parametrar, typfel, 405, 415, okänd route m.m.). Här läggs våra egna
 * exceptions till, samt ett skyddsnät för allt annat.
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // --- Egna exceptions från servicelagret ---

    @ExceptionHandler(NotFoundException.class)
    public ProblemDetail handleNotFound(NotFoundException ex) {
        return problem(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(ConflictException.class)
    public ProblemDetail handleConflict(ConflictException ex) {
        return problem(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(BadRequestException.class)
    public ProblemDetail handleBadRequest(BadRequestException ex) {
        return problem(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(DateTimeParseException.class)
    public ProblemDetail handleDateTimeParse(DateTimeParseException ex) {
        return problem(HttpStatus.BAD_REQUEST,
                "Ogiltigt datum: '" + ex.getParsedString() + "'. Använd formatet ÅÅÅÅ-MM-DD.");
    }

    /**
     * Skyddsnät om en unik constraint i databasen bryts. Servicen kontrollerar dubbletter innan
     * den sparar, så det här ska normalt inte hända (förutom vid samtidiga anrop).
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrity(DataIntegrityViolationException ex) {
        logger.warn("Dataintegritetsfel: {}", ex.getMostSpecificCause().getMessage());
        return problem(HttpStatus.CONFLICT, "Ändringen krockar med befintliga data.");
    }

    /**
     * Säkerhetsfel ska inte hanteras här. De kastas vidare så att Spring Security
     * (ExceptionTranslationFilter) ger 401/403 precis som förut. Utan den här metoden skulle
     * handleUnexpected nedan fånga t.ex. ett nekat @PreAuthorize och göra det till 500.
     */
    @ExceptionHandler({AccessDeniedException.class, AuthenticationException.class})
    public void rethrowSecurityException(RuntimeException ex) {
        throw ex;
    }

    /**
     * Allt oväntat blir 500 med ett generiskt meddelande. Detaljerna loggas men skickas aldrig till klienten.
     */
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex, WebRequest request) {
        logger.error("Oväntat fel vid {}", request.getDescription(false), ex);
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "Ett internt fel uppstod.");
    }

    // --- Spring MVC:s egna fel, med svenska meddelanden där det är vanligast ---

    /**
     * Valideringsfel från @Valid: 400 med en lista över fält och fel.
     */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {

        List<Map<String, String>> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> Map.of(
                        "field", error.getField(),
                        "message", String.valueOf(error.getDefaultMessage())))
                .toList();

        ProblemDetail body = problem(HttpStatus.BAD_REQUEST, "Valideringen misslyckades.");
        body.setProperty("errors", errors);
        return handleExceptionInternal(ex, body, headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {

        ProblemDetail body = problem(HttpStatus.BAD_REQUEST, "Begärans innehåll kunde inte läsas.");
        return handleExceptionInternal(ex, body, headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleTypeMismatch(
            TypeMismatchException ex, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {

        ProblemDetail body = problem(HttpStatus.BAD_REQUEST,
                "Ogiltigt värde för '" + ex.getPropertyName() + "': '" + ex.getValue() + "'.");
        return handleExceptionInternal(ex, body, headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleMissingServletRequestParameter(
            MissingServletRequestParameterException ex, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {

        ProblemDetail body = problem(HttpStatus.BAD_REQUEST,
                "Parametern '" + ex.getParameterName() + "' saknas.");
        return handleExceptionInternal(ex, body, headers, status, request);
    }

    private static ProblemDetail problem(HttpStatus status, @Nullable String detail) {
        return ProblemDetail.forStatusAndDetail(status, detail);
    }
}
