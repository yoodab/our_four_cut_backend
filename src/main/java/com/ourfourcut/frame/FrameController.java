package com.ourfourcut.frame;

import com.ourfourcut.frame.dto.FrameDto;
import com.ourfourcut.frame.dto.SaveFrameRequest;
import com.ourfourcut.security.UserPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/frames")
public class FrameController {

    private final FrameService frameService;

    public FrameController(FrameService frameService) {
        this.frameService = frameService;
    }

    /**
     * 나만의 프레임 업로드 (PNG)
     */
    @PostMapping("/upload")
    public ResponseEntity<FrameDto> upload(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam("file") MultipartFile file,
            @RequestParam("frameName") String frameName,
            @RequestParam(value = "isPublic", defaultValue = "false") boolean isPublic
    ) {
        FrameDto dto = frameService.uploadFrame(principal.getUsername(), file, frameName, isPublic);
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    /**
     * 공개 프레임 스토어 목록 (내가 소유한 프레임 제외)
     */
    @GetMapping("/store")
    public ResponseEntity<List<FrameDto>> store(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(frameService.getStoreFrames(principal.getUsername()));
    }

    /**
     * 스토어 프레임 소장하기(담기)
     */
    @PostMapping("/save")
    public ResponseEntity<Void> save(@AuthenticationPrincipal UserPrincipal principal, @RequestBody SaveFrameRequest req) {
        frameService.saveFrame(principal.getUsername(), req.frameId());
        return ResponseEntity.ok().build();
    }

    /**
     * 나의 프레임 목록 (내 업로드 + 소장한 프레임 통합)
     */
    @GetMapping("/my")
    public ResponseEntity<List<FrameDto>> my(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(frameService.getMyFrames(principal.getUsername()));
    }

    /**
     * 하이브리드 플로우용 "템플릿 프레임" 목록 조회
     * - A: 일반 프레임 (배경색 변경 가능)
     * - B: 콜라보 프레임 (촬영 오버레이 + 편집 Lock)
     */
    @GetMapping("/templates")
    public ResponseEntity<List<FrameDto>> templates(
            @RequestParam("mode") FrameMode mode
    ) {
        return ResponseEntity.ok(frameService.getTemplateFrames(mode));
    }
}
