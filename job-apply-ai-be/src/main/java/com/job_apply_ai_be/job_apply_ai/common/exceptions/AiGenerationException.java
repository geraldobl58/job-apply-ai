package com.job_apply_ai_be.job_apply_ai.common.exceptions;

import org.springframework.http.HttpStatus;

/**
 * Thrown when the call to an AI provider fails (network/HTTP error) or the
 * response cannot be parsed into the expected shape.
 */
public class AiGenerationException extends ApiException {
    public AiGenerationException(String message) {
        super(HttpStatus.BAD_GATEWAY, message);
    }
}
