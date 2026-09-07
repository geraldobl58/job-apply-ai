package com.job_apply_ai_be.job_apply_ai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
// Sem isso os metodos @Scheduled sao ignorados em silencio — nao é erro, so nunca roda.
@EnableScheduling
public class JobApplyAiApplication {

	public static void main(String[] args) {
		SpringApplication.run(JobApplyAiApplication.class, args);
	}

}
