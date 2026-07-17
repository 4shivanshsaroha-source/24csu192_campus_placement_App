package com.careerconnect.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Binds assignment Section 8.5 config keys:
 *   ollama.base-url
 *   ollama.model
 *   ollama.connect-timeout-seconds
 *   ollama.read-timeout-seconds
 *
 * Deliberately uses the project's own "ollama.*" prefix rather than Spring AI's
 * "spring.ai.ollama.*" prefix — keeping the config surface in the assignment contract.
 */
@ConfigurationProperties(prefix = "ollama")
public class OllamaProperties {

    private String baseUrl = "http://localhost:11434";
    private String model = "llama3";
    private int connectTimeoutSeconds = 3;
    private int readTimeoutSeconds = 60;

    public String getBaseUrl() { return baseUrl; }
    public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public int getConnectTimeoutSeconds() { return connectTimeoutSeconds; }
    public void setConnectTimeoutSeconds(int connectTimeoutSeconds) {
        this.connectTimeoutSeconds = connectTimeoutSeconds;
    }
    public int getReadTimeoutSeconds() { return readTimeoutSeconds; }
    public void setReadTimeoutSeconds(int readTimeoutSeconds) {
        this.readTimeoutSeconds = readTimeoutSeconds;
    }
}
