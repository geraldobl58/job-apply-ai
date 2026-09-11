package com.job_apply_ai_be.job_apply_ai.common.exceptions;

import org.springframework.http.HttpStatus;

/**
 * Thrown when an uploaded file fails a basic validation (tipo/tamanho errado,
 * arquivo vazio) antes de qualquer processamento mais caro (parse de PDF,
 * chamada de IA).
 */
public class InvalidFileException extends ApiException {
    public InvalidFileException(String message) {
        super(HttpStatus.BAD_REQUEST, message);
    }
}
