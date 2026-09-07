package com.job_apply_ai_be.job_apply_ai;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class JobApplyAiApplicationTests {

	@Test
	void contextLoads() {
	}

}
