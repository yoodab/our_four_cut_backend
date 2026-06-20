package com.ourfourcut.admin;

import com.ourfourcut.admin.dto.AdminUserDto;
import com.ourfourcut.frame.Frame;
import com.ourfourcut.frame.FrameRepository;
import com.ourfourcut.frame.UserSavedFrameRepository;
import com.ourfourcut.upload.Upload;
import com.ourfourcut.upload.UploadRepository;
import com.ourfourcut.upload.UploadStorage;
import com.ourfourcut.user.User;
import com.ourfourcut.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final UploadRepository uploadRepository;
    private final UploadStorage uploadStorage;
    private final FrameRepository frameRepository;
    private final UserSavedFrameRepository userSavedFrameRepository;

    public AdminService(
            UserRepository userRepository,
            UploadRepository uploadRepository,
            UploadStorage uploadStorage,
            FrameRepository frameRepository,
            UserSavedFrameRepository userSavedFrameRepository
    ) {
        this.userRepository = userRepository;
        this.uploadRepository = uploadRepository;
        this.uploadStorage = uploadStorage;
        this.frameRepository = frameRepository;
        this.userSavedFrameRepository = userSavedFrameRepository;
    }

    @Transactional(readOnly = true)
    public List<AdminUserDto> getUsers() {
        return userRepository.findAllOrderByApprovalAndCreatedAt().stream()
                .map(u -> new AdminUserDto(u.getId(), u.getUsername(), u.getRole().name(), u.isApproved(), u.getCreatedAt()))
                .toList();
    }

    @Transactional
    public void approveUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));
        user.setApproved(true);
        userRepository.save(user);
    }

    /**
     * 사용자 삭제 (연관 데이터/파일까지 최대한 정리)
     */
    @Transactional
    public void deleteUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));

        // 1) 업로드 결과물(파일+DB) 정리
        List<Upload> uploads = uploadRepository.findByUserIdWithUser(userId);
        for (Upload up : uploads) {
            try { uploadStorage.deleteByPublicUrl(up.getPhotoUrl()); } catch (Exception ignored) {}
            try { uploadStorage.deleteByPublicUrl(up.getVideoUrl()); } catch (Exception ignored) {}
            uploadRepository.delete(up);
        }

        // 2) 유저가 "담아온" 관계 삭제
        userSavedFrameRepository.deleteAllByUserId(userId);

        // 3) 유저가 소유한 프레임 삭제 (다른 유저가 담았을 수 있으니 관계 먼저 제거)
        List<Frame> ownedFrames = frameRepository.findByUserId(userId);
        if (!ownedFrames.isEmpty()) {
            List<Long> frameIds = ownedFrames.stream().map(Frame::getId).toList();
            userSavedFrameRepository.deleteAllByFrameIds(frameIds);

            for (Frame f : ownedFrames) {
                try { uploadStorage.deleteByPublicUrl(f.getImageUrl()); } catch (Exception ignored) {}
                frameRepository.delete(f);
            }
        }

        // 4) 최종 유저 삭제
        userRepository.delete(user);
    }
}

