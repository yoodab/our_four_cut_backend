package com.ourfourcut.upload.dto;

import java.time.LocalDateTime;

public record AdminUploadDto(
        Long id,
        Long userId,
        String username,
        String photoUrl,
        String videoUrl,
        LocalDateTime createdAt,
        LocalDateTime expiredAt
) {}

