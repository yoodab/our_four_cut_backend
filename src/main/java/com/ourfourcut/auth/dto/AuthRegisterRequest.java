package com.ourfourcut.auth.dto;

public record AuthRegisterRequest(
        String username,
        String password
) {}

