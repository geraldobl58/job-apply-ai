package com.job_apply_ai_be.job_apply_ai.job.mapper;

import com.job_apply_ai_be.job_apply_ai.common.scraping.RawJob;
import com.job_apply_ai_be.job_apply_ai.job.dto.JobRequestDTO;
import com.job_apply_ai_be.job_apply_ai.job.dto.JobResponseDTO;
import com.job_apply_ai_be.job_apply_ai.job.entities.Job;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface IJobMapper {

    // matchScore, remoteEligibleLatam e saved nao vem do cliente: os dois primeiros
    // sao calculados (Fase 3 e SPEC 05), o terceiro tem endpoint proprio (toggleSaved).
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "matchScore", ignore = true)
    @Mapping(target = "remoteEligibleLatam", ignore = true)
    @Mapping(target = "saved", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Job toEntity(JobRequestDTO job);

    JobResponseDTO toResponse(Job job);

    /** Copia os campos do request por cima de uma entidade ja gerenciada pelo JPA. */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "matchScore", ignore = true)
    @Mapping(target = "remoteEligibleLatam", ignore = true)
    @Mapping(target = "saved", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(JobRequestDTO request, @MappingTarget Job job);

    /**
     * Vaga vinda do coletor. Mesmos campos ignorados do cadastro manual: o que
     * o ATS manda tambem nao pode definir score nem marcar a vaga como salva.
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "matchScore", ignore = true)
    @Mapping(target = "remoteEligibleLatam", ignore = true)
    @Mapping(target = "saved", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Job toEntity(RawJob raw);
}
