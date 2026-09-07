package com.job_apply_ai_be.job_apply_ai.profile.repositories;

import com.job_apply_ai_be.job_apply_ai.profile.entities.Profile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ProfileRepository extends JpaRepository<Profile, UUID> {

    // O email é unique: checar antes transforma o erro do banco (500) em 409.
    boolean existsByEmail(String email);

    // Mesma checagem no update, ignorando o proprio registro — senao o perfil
    // colidiria com ele mesmo ao salvar sem trocar de email.
    boolean existsByEmailAndIdNot(String email, UUID id);
}
