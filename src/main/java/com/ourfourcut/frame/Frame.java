package com.ourfourcut.frame;

import com.ourfourcut.user.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "frames")
public class Frame {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * NULL 허용(공용 프레임용)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "frame_name", nullable = false, length = 100)
    private String frameName;

    /**
     * 예: /uploads/frames/{uuid}.png
     */
    @Column(name = "image_url", nullable = false, length = 300)
    private String imageUrl;

    @Column(name = "is_public", nullable = false)
    private boolean isPublic = false;

    /**
     * 하이브리드 플로우용 A/B 타입 구분 + 기존 USER 프레임 구분
     * - 기존 데이터와의 마이그레이션을 위해 nullable 허용(서비스 레벨에서 기본값 보정)
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "frame_mode", length = 10)
    private FrameMode frameMode;

    /**
     * 슬롯 메타데이터 JSON (배열)
     * 예: [{"x_percent":0.1,"y_percent":0.1,"width_percent":0.8,"height_percent":0.2,"scale":1.1,"offset_x":0,"offset_y":-4}, ...]
     */
    @Column(name = "slots_metadata", columnDefinition = "TEXT")
    private String slotsMetadataJson;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (frameMode == null) {
            // 기존 데이터 호환: 유저 소유면 USER, 공용이면 A로 기본 설정
            frameMode = (user == null) ? FrameMode.A : FrameMode.USER;
        }
    }
}
