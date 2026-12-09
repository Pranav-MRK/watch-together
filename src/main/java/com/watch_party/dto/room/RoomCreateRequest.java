package com.watch_party.dto.room;

import com.watch_party.enums.RoomVisibility;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RoomCreateRequest {

    @NotBlank(message = "Room name is required")
    @Size(min = 3, max = 100, message = "Room name must be between 3 and 100 characters")
    private String name;

    @NotNull(message = "Room visibility is required")
    private RoomVisibility visibility;

    @NotNull(message = "Maximum participants is required")
    @Min(value = 2, message = "A room must allow at least 2 participants")
    @Max(value = 50, message = "A room cannot exceed 50 participants")
    private Integer maxParticipants;
}
