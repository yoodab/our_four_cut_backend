package com.ourfourcut.admin;

import com.ourfourcut.admin.dto.AdminUserDto;
import com.ourfourcut.frame.FrameService;
import com.ourfourcut.frame.FrameMode;
import com.ourfourcut.frame.dto.FrameDto;
import com.ourfourcut.upload.UploadService;
import com.ourfourcut.upload.dto.AdminUploadDto;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;
    private final UploadService uploadService;
    private final FrameService frameService;

    public AdminController(AdminService adminService, UploadService uploadService, FrameService frameService) {
        this.adminService = adminService;
        this.uploadService = uploadService;
        this.frameService = frameService;
    }

    /**
     * 전체 가입자 조회 (승인 대기 + 승인 완료 포함)
     */
    @GetMapping("/users")
    public ResponseEntity<List<AdminUserDto>> users() {
        return ResponseEntity.ok(adminService.getUsers());
    }

    /**
     * 가입 승인
     */
    @PatchMapping("/users/{id}/approve")
    public ResponseEntity<Void> approve(@PathVariable("id") Long userId) {
        adminService.approveUser(userId);
        return ResponseEntity.ok().build();
    }

    /**
     * 사용자 삭제 (연관 데이터 정리 포함)
     */
    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable("id") Long userId) {
        adminService.deleteUser(userId);
        return ResponseEntity.ok().build();
    }

    /**
     * 유저별 업로드 사진 모니터링 (user_id 있으면 필터링)
     */
    @GetMapping("/uploads")
    public ResponseEntity<List<AdminUploadDto>> uploads(@RequestParam(value = "user_id", required = false) Long userId) {
        return ResponseEntity.ok(uploadService.getAdminUploads(userId));
    }

    /**
     * 업로드 데이터 수동 강제 즉시 삭제 (디스크 + DB)
     */
    @DeleteMapping("/uploads/{id}")
    public ResponseEntity<Void> deleteUpload(@PathVariable("id") Long uploadId) {
        uploadService.deleteUploadById(uploadId);
        return ResponseEntity.ok().build();
    }

    /**
     * 공용 프레임 목록/업로드/삭제 (ADMIN 전용)
     */
    @GetMapping("/frames/common")
    public ResponseEntity<List<FrameDto>> commonFrames() {
        return ResponseEntity.ok(frameService.getCommonFrames());
    }

    @PostMapping("/frames/common/upload")
    public ResponseEntity<FrameDto> uploadCommonFrame(
            @RequestParam("file") MultipartFile file,
            @RequestParam("frameName") String frameName,
            @RequestParam(value = "isPublic", defaultValue = "true") boolean isPublic,
            @RequestParam(value = "mode", defaultValue = "A") FrameMode mode,
            /**
             * 슬롯 메타데이터 JSON 문자열(배열). 어드민 제작툴에서 생성된 값을 그대로 전달.
             * 미전달 시 []로 저장.
             */
            @RequestParam(value = "slotsMetadata", required = false) String slotsMetadata
    ) {
        return ResponseEntity.ok(frameService.uploadCommonFrame(file, frameName, isPublic, mode, slotsMetadata));
    }

    @DeleteMapping("/frames/common/{id}")
    public ResponseEntity<Void> deleteCommonFrame(@PathVariable("id") Long frameId) {
        frameService.deleteCommonFrame(frameId);
        return ResponseEntity.ok().build();
    }
}
