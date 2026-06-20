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
@Table(
        name = "user_saved_frames",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_user_saved_frames_user_frame",
                        columnNames = {"user_id", "frame_id"}
                )
        }
)
public class UserSavedFrame {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "frame_id", nullable = false)
    private Frame frame;

    @Column(name = "saved_at", nullable = false)
    private LocalDateTime savedAt;

    @PrePersist
    void prePersist() {
        if (savedAt == null) {
            savedAt = LocalDateTime.now();
        }
    }
}

