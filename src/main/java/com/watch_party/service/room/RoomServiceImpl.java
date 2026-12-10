package com.watch_party.service.room;


import com.watch_party.dto.room.RoomCreateRequest;
import com.watch_party.dto.room.RoomDetailsResponse;
import com.watch_party.dto.room.RoomResponse;
import com.watch_party.entity.PlaybackState;
import com.watch_party.entity.Room;
import com.watch_party.entity.RoomMember;
import com.watch_party.entity.User;
import com.watch_party.enums.MembershipStatus;
import com.watch_party.enums.RoomRole;
import com.watch_party.enums.RoomStatus;
import com.watch_party.enums.RoomVisibility;
import com.watch_party.repository.PlaybackStateRepository;
import com.watch_party.repository.RoomMemberRepository;
import com.watch_party.repository.RoomRepository;
import com.watch_party.repository.UserRepository;
import com.watch_party.util.InvitationCodeGenerator;
import com.watch_party.util.RoomCodeGenerator;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RoomServiceImpl implements RoomService {
    private final RoomRepository roomRepository;
    private final RoomMemberRepository roomMemberRepository;
    private final PlaybackStateRepository playbackStateRepository;
    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;
    private final RoomCodeGenerator roomCodeGenerator;
    private final InvitationCodeGenerator invitationCodeGenerator;

    @Override
    @Transactional
    public RoomResponse createRoom(RoomCreateRequest request, Long hostId){
        User host = userRepository.findById(hostId)
                .orElseThrow(() ->
                        new RuntimeException("User not found")
                );

        // 2. Generate a unique room code
        String roomCode;
        do {
            roomCode = roomCodeGenerator.generateCode();
        }while (roomRepository.existsByRoomCode(roomCode));
//            Generate invitation code

        String rawInvitationCode = null;
        String invitationCodeHash = null;

        if (request.getVisibility() == RoomVisibility.PRIVATE) {
            rawInvitationCode = invitationCodeGenerator.generateCode();

            invitationCodeHash = passwordEncoder.encode(rawInvitationCode);
        }

//            Create new room

        Room room = new Room();
        room.setRoomCode(roomCode);
        room.setName(request.getName());
        room.setHost(host);
        room.setVisibility(request.getVisibility());
        room.setStatus(RoomStatus.WAITING);
        room.setMaxParticipants(request.getMaxParticipants());
        room.setInvitationCodeHash(invitationCodeHash);

        Room savedRoom = roomRepository.save(room);


//            Register creator as HOST

        RoomMember hostMembership = new RoomMember();

        hostMembership.setRoom(savedRoom);
        hostMembership.setUser(host);
        hostMembership.setRole(RoomRole.HOST);
        hostMembership.setStatus(MembershipStatus.ACTIVE);

        roomMemberRepository.save(hostMembership);


//            Initialize playback state
        PlaybackState playbackState = new PlaybackState();
        playbackState.setRoom(savedRoom);
        playbackState.setCurrentPosition(0.0);
        playbackState.setIsPlaying(false);
        playbackState.setUpdatedBy(host);

        playbackStateRepository.save(playbackState);
        return new RoomResponse(
                savedRoom.getId(),
                savedRoom.getRoomCode(),
                savedRoom.getName(),
                host.getId(),
                host.getUsername(),
                savedRoom.getVideoUrl(),
                savedRoom.getVisibility(),
                savedRoom.getStatus(),
                savedRoom.getMaxParticipants(),
                savedRoom.getCreatedAt(),
                rawInvitationCode
        );



    }

    @Override
    @Transactional(readOnly = true)
    public RoomDetailsResponse getRoomDetails(
            String roomCode,
            Long userId
    ) {
        Room room = roomRepository.findByRoomCode(roomCode)
                .orElseThrow(() ->
                        new RuntimeException("Room not found")
                );

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User not found")
                );

        if (room.getVisibility() == RoomVisibility.PRIVATE) {

            boolean isActiveMember =
                    roomMemberRepository.existsByRoomAndUserAndStatus(
                            room,
                            user,
                            MembershipStatus.ACTIVE
                    );

            if (!isActiveMember) {
                throw new org.springframework.security.access.AccessDeniedException(
                        "You are not a member of this private room"
                );
            }
        }

        long participantCount =
                roomMemberRepository.countByRoomAndStatus(
                        room,
                        MembershipStatus.ACTIVE
                );

        return new RoomDetailsResponse(
                room.getId(),
                room.getRoomCode(),
                room.getName(),
                room.getHost().getId(),
                room.getHost().getUsername(),
                room.getVideoUrl(),
                room.getVisibility(),
                room.getStatus(),
                room.getMaxParticipants(),
                participantCount,
                room.getCreatedAt()
        );
    }
}
