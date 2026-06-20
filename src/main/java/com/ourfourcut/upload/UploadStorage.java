package com.ourfourcut.upload;

import com.ourfourcut.config.AppProperties;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

/**
 * 업로드 파일을 로컬 디스크에 안전하게 저장/삭제하는 유틸.
 * - URL(/uploads/**) ↔ 물리 경로(app.upload-dir) 매핑을 일관되게 관리
 */
@Component
public class UploadStorage {

    private final AppProperties appProperties;

    public UploadStorage(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    public Path uploadRoot() {
        return Path.of(appProperties.uploadDir()).toAbsolutePath().normalize();
    }

    public StoredFile savePhotoPng(MultipartFile photo) {
        return save(photo, "photos", "png");
    }

    public StoredFile saveVideo(MultipartFile video, String ext) {
        return save(video, "videos", ext);
    }

    private StoredFile save(MultipartFile file, String subDir, String ext) {
        Path root = uploadRoot();
        Path dir = root.resolve(subDir);
        try {
            Files.createDirectories(dir);
        } catch (IOException e) {
            throw new IllegalStateException("업로드 디렉토리 생성 실패: " + dir, e);
        }

        String filename = UUID.randomUUID() + "." + ext;
        Path target = dir.resolve(filename).normalize();
        if (!target.startsWith(dir)) {
            throw new IllegalStateException("잘못된 파일 경로입니다.");
        }

        try {
            file.transferTo(target);
        } catch (IOException e) {
            throw new IllegalStateException("파일 저장 실패", e);
        }

        String url = "/uploads/" + subDir + "/" + filename;
        return new StoredFile(target, url);
    }

    /**
     * /uploads/** URL을 실제 파일 경로로 변환하여 삭제 (경로 탈출 방지 포함)
     */
    public void deleteByPublicUrl(String publicUrl) {
        if (publicUrl == null || publicUrl.isBlank()) return;
        String normalized = publicUrl.trim();
        if (!normalized.startsWith("/uploads/")) return;

        String rel = normalized.substring("/uploads/".length());
        Path root = uploadRoot();
        Path target = root.resolve(rel).normalize();

        if (!target.startsWith(root)) {
            // path traversal 방지
            return;
        }
        try {
            Files.deleteIfExists(target);
        } catch (IOException e) {
            // 스케줄러/어드민 삭제의 경우 "최대한 지우기"가 목표 → 예외는 상위에서 정책적으로 처리
            throw new IllegalStateException("파일 삭제 실패: " + target, e);
        }
    }

    public record StoredFile(Path path, String publicUrl) {}
}

