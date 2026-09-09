package com.job_apply_ai_be.job_apply_ai.common.exceptions;

import org.springframework.http.HttpStatus;

/**
 * Thrown when a status transition is requested from a status that does not
 * allow it (e.g. approving a JobApplication that was never submitted).
 */
public class InvalidStatusTransitionException extends ApiException {
    public InvalidStatusTransitionException(String message) {
        super(HttpStatus.CONFLICT, message);
    }
}
