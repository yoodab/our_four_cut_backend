package com.ourfourcut.upload;

import com.ourfourcut.upload.dto.AdminUploadDto;
import com.ourfourcut.upload.dto.DownloadDto;
import com.ourfourcut.upload.dto.UploadResponse;
import com.ourfourcut.user.User;
import com.ourfourcut.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UploadService {

    private final UserRepository userRepository;
    private final UploadRepository uploadRepository;
    private final UploadStorage uploadStorage;

    public UploadService(UserRepository userRepository, UploadRepository uploadRepository, UploadStorage uploadStorage) {
        this.userRepository = userRepository;
        this.uploadRepository = uploadRepository;
        this.uploadStorage = uploadStorage;
    }

    @Transactional
    public UploadResponse upload(String username, MultipartFile photo, MultipartFile video) {
        if (photo == null || photo.isEmpty()) throw new IllegalArgumentException("photo(PNG) 파일이 필요합니다.");

        String photoCt = photo.getContentType();
        if (photoCt == null || !(photoCt.equalsIgnoreCase("image/png") || photoCt.equalsIgnoreCase("image/x-png"))) {
            throw new IllegalArgumentException("photo는 PNG만 업로드할 수 있습니다.");
        }

        if (video != null && !video.isEmpty()) {
            String vct = video.getContentType();
            // 브라우저에 따라 webm/mp4 모두 가능
            if (vct != null && !(vct.startsWith("video/") || vct.equalsIgnoreCase("application/octet-stream"))) {
                throw new IllegalArgumentException("video는 동영상 파일만 업로드할 수 있습니다.");
            }
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));

        UploadStorage.StoredFile savedPhoto = uploadStorage.savePhotoPng(photo);

        String videoUrl = null;
        if (video != null && !video.isEmpty()) {
            String ext = guessVideoExt(video);
            UploadStorage.StoredFile savedVideo = uploadStorage.saveVideo(video, ext);
            videoUrl = savedVideo.publicUrl();
        }

        Upload up = new Upload();
        up.setUser(user);
        up.setPhotoUrl(savedPhoto.publicUrl());
        up.setVideoUrl(videoUrl);
        up.setCreatedAt(LocalDateTime.now());
        up.setExpiredAt(LocalDateTime.now().plusHours(24));

        Upload saved = uploadRepository.save(up);
        return new UploadResponse(saved.getId(), saved.getPhotoUrl(), saved.getVideoUrl(), saved.getExpiredAt());
    }

    @Transactional(readOnly = true)
    public DownloadDto getDownload(Long id) {
        if (id == null) return DownloadDto.expired("유효하지 않은 접근입니다.");

        Upload up = uploadRepository.findByIdWithUser(id);
        if (up == null) {
            return DownloadDto.expired("본 사진은 개인정보 보호 및 유효기간(24시간) 정책에 따라 안전하게 영구 파기되었습니다.");
        }

        boolean expired = up.getExpiredAt() != null && up.getExpiredAt().isBefore(LocalDateTime.now());
        if (expired) {
            return DownloadDto.expired("본 사진은 개인정보 보호 및 유효기간(24시간) 정책에 따라 안전하게 영구 파기되었습니다.");
        }

        return new DownloadDto(
                false,
                null,
                up.getId(),
                up.getPhotoUrl(),
                up.getVideoUrl(),
                up.getExpiredAt()
        );
    }

    @Transactional(readOnly = true)
    public List<AdminUploadDto> getAdminUploads(Long userId) {
        return uploadRepository.findAllAdmin(userId).stream()
                .map(u -> new AdminUploadDto(
                        u.getId(),
                        u.getUser().getId(),
                        u.getUser().getUsername(),
                        u.getPhotoUrl(),
                        u.getVideoUrl(),
                        u.getCreatedAt(),
                        u.getExpiredAt()
                ))
                .toList();
    }

    @Transactional
    public void deleteUploadById(Long id) {
        Upload up = uploadRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("업로드 데이터를 찾을 수 없습니다."));

        // 파일 먼저 삭제 (최대한 제거)
        try {
            uploadStorage.deleteByPublicUrl(up.getPhotoUrl());
        } catch (Exception ignored) {}
        try {
            uploadStorage.deleteByPublicUrl(up.getVideoUrl());
        } catch (Exception ignored) {}

        uploadRepository.delete(up);
    }

    @Transactional
    public int deleteExpiredUploads() {
        LocalDateTime now = LocalDateTime.now();
        List<Upload> targets = uploadRepository.findByExpiredAtBefore(now);
        int count = 0;
        for (Upload u : targets) {
            try {
                uploadStorage.deleteByPublicUrl(u.getPhotoUrl());
            } catch (Exception ignored) {}
            try {
                uploadStorage.deleteByPublicUrl(u.getVideoUrl());
            } catch (Exception ignored) {}
            uploadRepository.delete(u);
            count++;
        }
        return count;
    }

    private String guessVideoExt(MultipartFile video) {
        String ct = video.getContentType();
        if (ct == null) return "mp4";
        ct = ct.toLowerCase();
        if (ct.contains("webm")) return "webm";
        if (ct.contains("mp4")) return "mp4";
        return "mp4";
    }
}

