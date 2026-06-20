package com.ourfourcut.upload;

import com.ourfourcut.security.UserPrincipal;
import com.ourfourcut.upload.dto.DownloadDto;
import com.ourfourcut.upload.dto.UploadResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api")
public class UploadController {

    private final UploadService uploadService;

    public UploadController(UploadService uploadService) {
        this.uploadService = uploadService;
    }

    /**
     * 최종 결과물 업로드 (PNG + optional video)
     */
    @PostMapping("/upload")
    public ResponseEntity<UploadResponse> upload(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam("photo") MultipartFile photo,
            @RequestParam(value = "video", required = false) MultipartFile video
    ) {
        UploadResponse res = uploadService.upload(principal.getUsername(), photo, video);
        return ResponseEntity.status(HttpStatus.CREATED).body(res);
    }

    /**
     * QR/공유 링크 진입용 데이터 조회 (만료 시 expired=true 응답)
     * - 로그인 없이 접근 가능하도록 SecurityConfig에서 permitAll 처리
     */
    @GetMapping("/download/{id}")
    public ResponseEntity<DownloadDto> download(@PathVariable("id") Long id) {
        return ResponseEntity.ok(uploadService.getDownload(id));
    }
}

