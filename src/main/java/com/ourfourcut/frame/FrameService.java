package com.ourfourcut.frame;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ourfourcut.config.AppProperties;
import com.ourfourcut.frame.dto.FrameDto;
import com.ourfourcut.frame.dto.SlotMetadataDto;
import com.ourfourcut.user.User;
import com.ourfourcut.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class FrameService {

    private final AppProperties appProperties;
    private final UserRepository userRepository;
    private final FrameRepository frameRepository;
    private final UserSavedFrameRepository userSavedFrameRepository;
    private final com.ourfourcut.upload.UploadStorage uploadStorage;
    private final ObjectMapper objectMapper;

    public FrameService(
            AppProperties appProperties,
            UserRepository userRepository,
            FrameRepository frameRepository,
            UserSavedFrameRepository userSavedFrameRepository,
            com.ourfourcut.upload.UploadStorage uploadStorage,
            ObjectMapper objectMapper
    ) {
        this.appProperties = appProperties;
        this.userRepository = userRepository;
        this.frameRepository = frameRepository;
        this.userSavedFrameRepository = userSavedFrameRepository;
        this.uploadStorage = uploadStorage;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public FrameDto uploadFrame(String username, MultipartFile file, String frameName, boolean isPublic) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("PNG 파일이 필요합니다.");
        }
        if (frameName == null || frameName.isBlank()) {
            throw new IllegalArgumentException("frameName은 필수입니다.");
        }
        String contentType = file.getContentType();
        if (contentType == null || !(contentType.equalsIgnoreCase("image/png") || contentType.equalsIgnoreCase("image/x-png"))) {
            throw new IllegalArgumentException("PNG 파일만 업로드할 수 있습니다.");
        }

        User owner = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));

        Path uploadRoot = Path.of(appProperties.uploadDir()).toAbsolutePath().normalize();
        Path framesDir = uploadRoot.resolve("frames");

        try {
            Files.createDirectories(framesDir);
        } catch (IOException e) {
            throw new IllegalStateException("프레임 업로드 디렉토리 생성 실패", e);
        }

        String filename = UUID.randomUUID() + ".png";
        Path target = framesDir.resolve(filename);
        try {
            file.transferTo(target);
        } catch (IOException e) {
            throw new IllegalStateException("파일 저장 실패", e);
        }

        Frame frame = new Frame();
        frame.setUser(owner);
        frame.setFrameName(frameName.trim());
        frame.setPublic(isPublic);
        frame.setImageUrl("/uploads/frames/" + filename);
        frame.setFrameMode(FrameMode.USER);
        frame.setSlotsMetadataJson(null);
        frame.setCreatedAt(LocalDateTime.now());

        Frame saved = frameRepository.save(frame);
        return toDto(saved);
    }

    /**
     * 공용 프레임 업로드 (ADMIN 전용)
     * - user=NULL 로 저장하여 "공용 프레임"으로 관리
     */
    @Transactional
    public FrameDto uploadCommonFrame(MultipartFile file, String frameName, boolean isPublic, FrameMode mode, String slotsMetadataJson) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("PNG 파일이 필요합니다.");
        }
        if (frameName == null || frameName.isBlank()) {
            throw new IllegalArgumentException("frameName은 필수입니다.");
        }
        String contentType = file.getContentType();
        if (contentType == null || !(contentType.equalsIgnoreCase("image/png") || contentType.equalsIgnoreCase("image/x-png"))) {
            throw new IllegalArgumentException("PNG 파일만 업로드할 수 있습니다.");
        }

        Path uploadRoot = Path.of(appProperties.uploadDir()).toAbsolutePath().normalize();
        Path framesDir = uploadRoot.resolve("frames");

        try {
            Files.createDirectories(framesDir);
        } catch (IOException e) {
            throw new IllegalStateException("프레임 업로드 디렉토리 생성 실패", e);
        }

        String filename = UUID.randomUUID() + ".png";
        Path target = framesDir.resolve(filename);
        try {
            file.transferTo(target);
        } catch (IOException e) {
            throw new IllegalStateException("파일 저장 실패", e);
        }

        Frame frame = new Frame();
        frame.setUser(null);
        frame.setFrameName(frameName.trim());
        frame.setPublic(isPublic);
        frame.setImageUrl("/uploads/frames/" + filename);
        frame.setFrameMode(mode == null ? FrameMode.A : mode);
        if (slotsMetadataJson != null && !slotsMetadataJson.isBlank()) {
            // JSON 유효성 검증(형식만)
            parseSlots(slotsMetadataJson);
            frame.setSlotsMetadataJson(slotsMetadataJson);
        } else {
            frame.setSlotsMetadataJson("[]");
        }
        frame.setCreatedAt(LocalDateTime.now());

        Frame saved = frameRepository.save(frame);
        return toDto(saved);
    }

    @Transactional(readOnly = true)
    public List<FrameDto> getTemplateFrames(FrameMode mode) {
        if (mode == null) throw new IllegalArgumentException("mode는 필수입니다.");
        return frameRepository.findTemplatesByMode(mode).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<FrameDto> getCommonFrames() {
        return frameRepository.findCommonFrames().stream().map(this::toDto).toList();
    }

    @Transactional
    public void deleteCommonFrame(Long frameId) {
        Frame frame = frameRepository.findById(frameId)
                .orElseThrow(() -> new IllegalArgumentException("프레임을 찾을 수 없습니다."));
        if (frame.getUser() != null) {
            throw new IllegalArgumentException("공용 프레임만 삭제할 수 있습니다.");
        }
        try { uploadStorage.deleteByPublicUrl(frame.getImageUrl()); } catch (Exception ignored) {}
        // 다른 유저가 담아둔 관계도 정리
        userSavedFrameRepository.deleteAllByFrameIds(List.of(frame.getId()));
        frameRepository.delete(frame);
    }

    @Transactional(readOnly = true)
    public List<FrameDto> getStoreFrames(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));
        return frameRepository.findStoreFrames(user.getId()).stream().map(this::toDto).toList();
    }

    @Transactional
    public void saveFrame(String username, Long frameId) {
        if (frameId == null) throw new IllegalArgumentException("frameId는 필수입니다.");

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));

        Frame frame = frameRepository.findById(frameId)
                .orElseThrow(() -> new IllegalArgumentException("프레임을 찾을 수 없습니다."));

        if (frame.getUser() != null && frame.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("내가 업로드한 프레임은 소장할 수 없습니다.");
        }

        if (userSavedFrameRepository.existsByUserIdAndFrameId(user.getId(), frameId)) {
            return; // 이미 소장됨이면 idempotent
        }

        UserSavedFrame usf = new UserSavedFrame();
        usf.setUser(user);
        usf.setFrame(frame);
        usf.setSavedAt(LocalDateTime.now());
        userSavedFrameRepository.save(usf);
    }

    @Transactional(readOnly = true)
    public List<FrameDto> getMyFrames(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));

        List<FrameDto> myUploaded = frameRepository.findByUserId(user.getId()).stream().map(this::toDto).toList();
        List<FrameDto> saved = userSavedFrameRepository.findAllByUserIdWithFrame(user.getId()).stream()
                .map(UserSavedFrame::getFrame)
                .map(this::toDto)
                .toList();

        // 간단히 합치되, 혹시라도 중복이 생기면 id 기준으로 제거
        return concatDistinctById(myUploaded, saved);
    }

    private List<FrameDto> concatDistinctById(List<FrameDto> a, List<FrameDto> b) {
        java.util.LinkedHashMap<Long, FrameDto> map = new java.util.LinkedHashMap<>();
        for (FrameDto dto : a) map.put(dto.id(), dto);
        for (FrameDto dto : b) map.put(dto.id(), dto);
        return List.copyOf(map.values());
    }

    private FrameDto toDto(Frame frame) {
        String owner = frame.getUser() == null ? null : frame.getUser().getUsername();
        FrameMode mode = frame.getFrameMode();
        if (mode == null) {
            mode = (frame.getUser() == null) ? FrameMode.A : FrameMode.USER;
        }

        List<SlotMetadataDto> slots = parseSlots(frame.getSlotsMetadataJson());
        return new FrameDto(frame.getId(), frame.getFrameName(), frame.getImageUrl(), frame.isPublic(), owner, mode.name(), slots);
    }

    private List<SlotMetadataDto> parseSlots(String json) {
        if (json == null || json.isBlank()) return List.of();
        try {
            return objectMapper.readValue(json, new TypeReference<List<SlotMetadataDto>>() {});
        } catch (Exception e) {
            // 데이터가 망가져 있어도 앱이 죽지 않도록 빈 배열로 degrade
            return List.of();
        }
    }
}
