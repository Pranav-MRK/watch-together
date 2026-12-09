
package com.watch_party.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "playback_states")
@Getter
@Setter
public class PlaybackState {

    @Id
    @Column(name = "room_id")
    private Long roomId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "room_id")
    private Room room;

    @Column(name = "current_position", nullable = false)
    private Double currentPosition = 0.0;

    @Column(name = "is_playing", nullable = false)
    private Boolean isPlaying = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by")
    private User updatedBy;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Version
    @Column(nullable = false)
    private Long version;

    @PrePersist
    protected void onCreate() {
        updatedAt = LocalDateTime.now();

        if (currentPosition == null) {
            currentPosition = 0.0;
        }

        if (isPlaying == null) {
            isPlaying = false;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
