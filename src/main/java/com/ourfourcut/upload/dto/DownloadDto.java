package com.ourfourcut.upload.dto;

import java.time.LocalDateTime;

/**
 * QR/공유 링크 진입용 응답 DTO
 */
public record DownloadDto(
        boolean expired,
        String message,
        Long id,
        String photoUrl,
        String videoUrl,
        LocalDateTime expireTime
) {
    public static DownloadDto expired(String message) {
        return new DownloadDto(true, message, null, null, null, null);
    }
}

