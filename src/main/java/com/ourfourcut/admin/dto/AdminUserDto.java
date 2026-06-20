package com.ourfourcut.admin.dto;

import java.time.LocalDateTime;

public record AdminUserDto(
        Long id,
        String username,
        String role,
        boolean isApproved,
        LocalDateTime createdAt
) {}

