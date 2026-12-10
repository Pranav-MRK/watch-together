package com.watch_party.controller;


import com.watch_party.dto.room.RoomCreateRequest;
import com.watch_party.dto.room.RoomDetailsResponse;
import com.watch_party.dto.room.RoomResponse;
import com.watch_party.security.CustomUserDetails;
import com.watch_party.service.room.RoomService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/rooms")
@RequiredArgsConstructor
public class RoomController {
    private final RoomService roomService;


    @PostMapping()
    public ResponseEntity<RoomResponse> createRoom(@Valid @RequestBody RoomCreateRequest request, @AuthenticationPrincipal CustomUserDetails currentUser){
        RoomResponse response = roomService.createRoom(
                request,
                currentUser.getId()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
    @GetMapping("/{roomCode}")
    public ResponseEntity<RoomDetailsResponse> getRoomDetails(
            @PathVariable String roomCode,
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        RoomDetailsResponse response =
                roomService.getRoomDetails(
                        roomCode,
                        currentUser.getId()
                );

        return ResponseEntity.ok(response);
    }
}
