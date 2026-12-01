package com.acme.config;

import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("external-api")
public record ExternalApiProperties(
        @NotNull String baseUrl,
        @NotNull String clientId,
        @NotNull String username,
        @NotNull String password
) {}
