package com.ourfourcut.upload.dto;

import java.time.LocalDateTime;

public record UploadResponse(
        Long id,
        String photoUrl,
        String videoUrl,
        LocalDateTime expireTime
) {}

