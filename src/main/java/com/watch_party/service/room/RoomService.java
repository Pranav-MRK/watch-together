package com.watch_party.service.room;

import com.watch_party.dto.room.RoomCreateRequest;
import com.watch_party.dto.room.RoomResponse;

public interface RoomService {

    RoomResponse createRoom(
            RoomCreateRequest request,
            Long hostId
    );
}