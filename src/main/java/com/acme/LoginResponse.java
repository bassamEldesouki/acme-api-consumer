package com.acme;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@JsonIgnoreProperties(ignoreUnknown = true)
public record LoginResponse(
    @NotBlank @NotNull String username,
    @NotBlank @NotNull String accessToken,
    @NotBlank @NotNull String refreshToken,
    @NotNull @Positive int expiresIn
) {}
