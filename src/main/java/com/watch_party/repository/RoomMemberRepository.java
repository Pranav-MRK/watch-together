package com.watch_party.repository;

import com.watch_party.entity.Room;
import com.watch_party.entity.RoomMember;
import com.watch_party.entity.User;
import com.watch_party.enums.MembershipStatus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoomMemberRepository
        extends JpaRepository<RoomMember, Long> {

    boolean existsByRoomAndUser(Room room, User user);

    long countByRoomAndStatus(Room room, MembershipStatus status);
    boolean existsByRoomAndUserAndStatus(
            Room room,
            User user,
            MembershipStatus status
    );
}
