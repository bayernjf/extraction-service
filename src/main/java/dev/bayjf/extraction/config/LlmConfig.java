package dev.bayjf.extraction.config;

import java.time.Duration;

/**
 * 大模型配置，全部来自环境变量（避免把密钥写进代码库）。
 *
 * <ul>
 *   <li>{@code EXTRACTION_LLM_BASE_URL}：OpenAI 兼容端点，默认 https://api.openai.com/v1</li>
 *   <li>{@code EXTRACTION_LLM_API_KEY}：API Key（必填，未设置时 /api/extract 返回 503）</li>
 *   <li>{@code EXTRACTION_LLM_MODEL}：模型名，默认 gpt-4o-mini</li>
 *   <li>{@code EXTRACTION_LLM_TIMEOUT_SECONDS}：单次请求超时秒数，默认 60</li>
 * </ul>
 */
public record LlmConfig(String baseUrl, String apiKey, String modelName, Duration timeout, int maxRetries) {

    public static final String ENV_BASE_URL = "EXTRACTION_LLM_BASE_URL";
    public static final String ENV_API_KEY = "EXTRACTION_LLM_API_KEY";
    public static final String ENV_MODEL = "EXTRACTION_LLM_MODEL";
    public static final String ENV_TIMEOUT_SECONDS = "EXTRACTION_LLM_TIMEOUT_SECONDS";

    public static final String DEFAULT_BASE_URL = "https://api.openai.com/v1";
    public static final String DEFAULT_MODEL = "gpt-4o-mini";
    public static final int DEFAULT_TIMEOUT_SECONDS = 60;
    public static final int DEFAULT_MAX_RETRIES = 1;

    /** 是否已配置 API Key（只有配了才会去构建 ChatModel） */
    public boolean isConfigured() {
        return apiKey != null && !apiKey.isBlank();
    }

    public static LlmConfig fromEnv() {
        String baseUrl = envOrDefault(ENV_BASE_URL, DEFAULT_BASE_URL);
        String model = envOrDefault(ENV_MODEL, DEFAULT_MODEL);
        long timeoutSeconds = Long.parseLong(envOrDefault(ENV_TIMEOUT_SECONDS, String.valueOf(DEFAULT_TIMEOUT_SECONDS)));
        return new LlmConfig(baseUrl, System.getenv(ENV_API_KEY), model, Duration.ofSeconds(timeoutSeconds), DEFAULT_MAX_RETRIES);
    }

    private static String envOrDefault(String key, String defaultValue) {
        String value = System.getenv(key);
        return (value == null || value.isBlank()) ? defaultValue : value.trim();
    }
}