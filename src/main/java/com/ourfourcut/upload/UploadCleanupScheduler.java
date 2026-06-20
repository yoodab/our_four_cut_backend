package com.ourfourcut.upload;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 24시간 수명주기 자동 파기 스케줄러
 * - 만료된 업로드 파일(디스크) + DB 레코드를 주기적으로 정리
 */
@Component
public class UploadCleanupScheduler {

    private final UploadService uploadService;

    public UploadCleanupScheduler(UploadService uploadService) {
        this.uploadService = uploadService;
    }

    /**
     * 매 1시간마다 정리 (원하는 경우 운영에서 cron으로 조정 가능)
     */
    @Scheduled(fixedDelay = 60 * 60 * 1000L)
    public void cleanup() {
        uploadService.deleteExpiredUploads();
    }
}

