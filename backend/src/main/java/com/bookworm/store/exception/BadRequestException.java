package com.bookworm.store.exception;

import java.util.List;

/** Request validation failure outside bean validation; maps to 400 with optional field errors. */
public class BadRequestException extends RuntimeException {

    public record FieldProblem(String field, String message) {
    }

    private final List<FieldProblem> errors;

    public BadRequestException(String message) {
        super(message);
        this.errors = List.of();
    }

    public BadRequestException(String field, String message) {
        super("Validation failed");
        this.errors = List.of(new FieldProblem(field, message));
    }

    public BadRequestException(List<FieldProblem> errors) {
        super("Validation failed");
        this.errors = errors;
    }

    public List<FieldProblem> getErrors() {
        return errors;
    }
}
