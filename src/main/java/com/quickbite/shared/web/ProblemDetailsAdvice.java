package com.quickbite.shared.web;

import com.quickbite.shared.exceptions.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@RestControllerAdvice
class ProblemDetailsAdvice extends ResponseEntityExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(ProblemDetailsAdvice.class);

    static final String BASE = "https://api.quickbite.example/problems/";

    @ExceptionHandler(NotFoundException.class)
    ProblemDetail notFound(NotFoundException e) {
        ProblemDetail p = problem(HttpStatus.NOT_FOUND, "not-found", "Resource not found", e.getMessage());
        p.setProperty("resource", e.getType());
        return p;
    }

    @ExceptionHandler(ItemUnavailableException.class)
    ProblemDetail itemUnavailable(ItemUnavailableException e) {
        ProblemDetail p = problem(HttpStatus.CONFLICT, "item-unavailable", "Menu item not available", e.getMessage());
        p.setProperty("menuItemId", e.getMenuItemId());
        return p;
    }

    @ExceptionHandler(RestaurantClosedException.class)
    ProblemDetail closed(RestaurantClosedException e) {
        return problem(HttpStatus.CONFLICT, "restaurant-closed", "Restaurant is closed", e.getMessage());
    }

    @ExceptionHandler(InvalidOrderException.class)
    ProblemDetail invalidOrder(InvalidOrderException e) {
        return problem(HttpStatus.UNPROCESSABLE_ENTITY, "invalid-order", "Order is not valid", e.getMessage());
    }

    @ExceptionHandler(IllegalOrderTransitionException.class)
    ProblemDetail illegalTransition(IllegalOrderTransitionException e) {
        ProblemDetail p = problem(HttpStatus.CONFLICT, "illegal-transition", "Order cannot change to that status", e.getMessage());
        p.setProperty("from", e.getFrom());
        p.setProperty("to", e.getTo());
        return p;
    }

    @ExceptionHandler(Exception.class)
    ProblemDetail unexpected(Exception e) {
        String reference = UUID.randomUUID().toString();
        log.error("Unexpected error, reference {}", reference, e);
        ProblemDetail p = problem(HttpStatus.INTERNAL_SERVER_ERROR, "internal-error", "Unexpected error", "Something went wrong on our side.");
        p.setProperty("reference", reference);
        return p;
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ProblemDetail p = ex.getBody();
        p.setType(URI.create(BASE + "validation"));
        p.setTitle("Request is not valid");
        p.setProperty("errors", ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> Map.of("field", fe.getField(), "message", Objects.requireNonNullElse(fe.getDefaultMessage(), "invalid")))
                .toList());
        return handleExceptionInternal(ex, p, headers, status, request);
    }

    private static ProblemDetail problem(HttpStatus status, String type, String title, String detail) {
        ProblemDetail p = ProblemDetail.forStatusAndDetail(status, detail);
        p.setType(URI.create(BASE + type));
        p.setTitle(title);
        return p;
    }
}