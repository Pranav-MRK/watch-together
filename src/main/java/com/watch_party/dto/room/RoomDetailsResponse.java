package com.watch_party.dto.room;

import com.watch_party.enums.RoomStatus;
import com.watch_party.enums.RoomVisibility;

import java.time.LocalDateTime;

public record RoomDetailsResponse(
        Long id,
        String roomCode,
        String name,
        Long hostId,
        String hostName,
        String videoUrl,
        RoomVisibility visibility,
        RoomStatus status,
        Integer maxParticipants,
        Long currentParticipants,
        LocalDateTime createdAt
) {
}