package com.job_apply_ai_be.job_apply_ai;

import org.springframework.boot.SpringApplication;

public class TestJobApplyAiApplication {

	public static void main(String[] args) {
		SpringApplication.from(JobApplyAiApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
