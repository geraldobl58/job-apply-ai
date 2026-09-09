package com.job_apply_ai_be.job_apply_ai.application.dto;

/**
 * Binario do .docx gerado (SPEC 10) + o nome de arquivo ja sanitizado.
 * Nao e resposta JSON — o controller devolve o conteudo direto como binario.
 */
public record DocxFileDTO(
        String filename,
        byte[] content
) {
}
