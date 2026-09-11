package com.job_apply_ai_be.job_apply_ai.profile.services.impl;

import com.job_apply_ai_be.job_apply_ai.profile.dto.ProfileRequestDTO;

public interface IProfileParseImpl {

    /**
     * Extrai o texto do PDF e chama a Claude pra estruturar num ProfileRequestDTO.
     * Devolvido sem validar — o usuario revisa/completa no formulario antes de
     * de fato salvar (POST/PUT ja validados). Lanca AiGenerationException se a
     * IA nao devolver um JSON valido.
     */
    ProfileRequestDTO parse(byte[] pdfBytes);
}
