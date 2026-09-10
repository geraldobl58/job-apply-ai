package com.job_apply_ai_be.job_apply_ai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

@SpringBootApplication
// Sem isso os metodos @Scheduled sao ignorados em silencio — nao é erro, so nunca roda.
@EnableScheduling
public class JobApplyAiApplication {

	public static void main(String[] args) {
		loadDotEnv();
		SpringApplication.run(JobApplyAiApplication.class, args);
	}

	/**
	 * run.sh faz "source .env" antes de subir a app, mas quem roda pela IDE (ex.: run
	 * configuration do IntelliJ chamando esta main direto) pula esse passo — a chave
	 * chega vazia e toda chamada a Claude falha com 401. Le o .env aqui, na propria
	 * app, pra funcionar nao importa como ela for iniciada.
	 *
	 * O working directory varia com quem inicia a app: run.sh/mvnw rodam de dentro de
	 * job-apply-ai-be, mas a run configuration padrao do IntelliJ nesse monorepo usa a
	 * raiz do repositorio como working directory — por isso checa os dois lugares.
	 */
	private static void loadDotEnv() {
		Path envFile = Stream.of(Path.of(".env"), Path.of("job-apply-ai-be", ".env"))
				.filter(Files::exists)
				.findFirst()
				.orElse(null);
		if (envFile == null) {
			return;
		}
		try {
			for (String line : Files.readAllLines(envFile)) {
				String trimmed = line.trim();
				if (trimmed.isEmpty() || trimmed.startsWith("#")) {
					continue;
				}
				int separator = trimmed.indexOf('=');
				if (separator < 0) {
					continue;
				}
				String key = trimmed.substring(0, separator).trim();
				String value = trimmed.substring(separator + 1).trim();
				if (System.getenv(key) == null && System.getProperty(key) == null) {
					System.setProperty(key, value);
				}
			}
		} catch (IOException ex) {
			throw new UncheckedIOException("Falha ao ler .env", ex);
		}
	}

}
