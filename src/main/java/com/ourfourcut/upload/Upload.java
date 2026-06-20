package com.ourfourcut.upload;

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
@Table(name = "uploads", indexes = {
        @Index(name = "idx_uploads_expired_at", columnList = "expired_at")
})
public class Upload {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /**
     * 예: /uploads/photos/{uuid}.png
     */
    @Column(name = "photo_url", nullable = false, length = 300)
    private String photoUrl;

    /**
     * 예: /uploads/videos/{uuid}.mp4 (또는 .webm)
     */
    @Column(name = "video_url", length = 300)
    private String videoUrl;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "expired_at", nullable = false)
    private LocalDateTime expiredAt;

    @PrePersist
    void prePersist() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (expiredAt == null) expiredAt = createdAt.plusHours(24);
    }
}

