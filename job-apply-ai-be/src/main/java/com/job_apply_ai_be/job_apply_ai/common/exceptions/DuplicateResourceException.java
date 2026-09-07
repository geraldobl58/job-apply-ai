package com.job_apply_ai_be.job_apply_ai.common.exceptions;

import org.springframework.http.HttpStatus;

/**
 * Thrown when trying to create a resource that already exists
 * (e.g. a unique field like category title is duplicated).
 */
public class DuplicateResourceException extends ApiException {
    public DuplicateResourceException(String message) {
        super(HttpStatus.CONFLICT, message);
    }
}
