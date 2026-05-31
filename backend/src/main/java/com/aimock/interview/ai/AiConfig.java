package com.aimock.interview.ai;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Selects the active {@link AiClient} implementation at startup based on
 * {@code app.ai.provider} and the presence of an API key. This single decision
 * point is why no other class needs to know whether AI is real or mocked.
 */
@Slf4j
@Configuration
public class AiConfig {

    @Bean
    public AiClient aiClient(AiProperties properties, ObjectMapper objectMapper) {
        boolean hasKey = properties.getApiKey() != null && !properties.getApiKey().isBlank();
        boolean useGemini = "gemini".equalsIgnoreCase(properties.getProvider())
                || ("auto".equalsIgnoreCase(properties.getProvider()) && hasKey);

        if (useGemini) {
            log.info("AI provider: Gemini (model={})", properties.getModel());
            return new GeminiAiClient(properties, objectMapper);
        }
        log.warn("AI provider: MOCK (no Gemini API key configured) — responses are sample data");
        return new MockAiClient();
    }
}
