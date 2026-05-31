package com.aimock.interview.ai;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * AI configuration bound from {@code app.ai.*}.
 *
 * <p>{@code provider}:
 * <ul>
 *   <li>{@code auto} (default) — use Gemini if an API key is present, else the mock</li>
 *   <li>{@code gemini} — force the real Gemini client</li>
 *   <li>{@code mock} — force the deterministic mock (great for tests/offline dev)</li>
 * </ul>
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "app.ai")
public class AiProperties {

    private String provider = "auto";
    private String apiKey;
    private String model = "gemini-1.5-flash";
    private String baseUrl = "https://generativelanguage.googleapis.com";
    private double temperature = 0.4;
    private Duration timeout = Duration.ofSeconds(30);
}
