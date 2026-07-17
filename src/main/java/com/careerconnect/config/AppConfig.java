package com.careerconnect.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Enables @ConfigurationProperties binding for OllamaProperties.
 */
@Configuration
@EnableConfigurationProperties(OllamaProperties.class)
public class AppConfig {
}
