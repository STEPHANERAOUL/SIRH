package com.todayholding.sirh.exception;

import java.util.List;

public class ValidationException extends SIRHException {
    private final List<String> errors;

    public ValidationException(String message, List<String> errors) {
        super(message);
        this.errors = errors;
    }

    public List<String> getErrors() {
        return errors;
    }
}