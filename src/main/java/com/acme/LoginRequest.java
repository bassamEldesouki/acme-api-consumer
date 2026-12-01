package com.acme;

public record LoginRequest(
        String username,
        String password
) {}
