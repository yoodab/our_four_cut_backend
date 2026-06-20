package com.ourfourcut.auth.dto;

public record AuthLoginRequest(
        String username,
        String password
) {}

