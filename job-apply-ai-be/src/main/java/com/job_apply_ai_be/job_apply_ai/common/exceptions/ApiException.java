package com.job_apply_ai_be.job_apply_ai.common.exceptions;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Base for all business exceptions in the application.
 * Each subclass just declares which HTTP status it maps to.
 */
@Getter
public abstract class ApiException extends RuntimeException {
    private final HttpStatus status;

    protected ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }
}
