package com.job_apply_ai_be.job_apply_ai.common.exceptions;

import org.springframework.http.HttpStatus;

public class NotFoundResourceException extends ApiException {
    public NotFoundResourceException(String message) {
        super(HttpStatus.NOT_FOUND, message);
    }
}
