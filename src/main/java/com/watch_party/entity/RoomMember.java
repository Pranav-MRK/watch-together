
package com.watch_party.entity;

import com.watch_party.enums.MembershipStatus;
import com.watch_party.enums.RoomRole;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "room_members",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_room_user",
                        columnNames = {"room_id", "user_id"}
                )
        },
        indexes = {
                @Index(name = "idx_room_members_user", columnList = "user_id"),
                @Index(name = "idx_room_members_room_status",
                        columnList = "room_id, status")
        }
)
@Getter
@Setter
public class RoomMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RoomRole role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MembershipStatus status;

    @Column(name = "joined_at", nullable = false, updatable = false)
    private LocalDateTime joinedAt;

    @PrePersist
    protected void onCreate() {
        joinedAt = LocalDateTime.now();

        if (role == null) {
            role = RoomRole.VIEWER;
        }

        if (status == null) {
            status = MembershipStatus.ACTIVE;
        }
    }
}
