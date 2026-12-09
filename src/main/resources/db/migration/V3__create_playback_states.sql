
CREATE TABLE playback_states (
    room_id BIGINT PRIMARY KEY,

    current_position DOUBLE PRECISION NOT NULL DEFAULT 0.0,

    is_playing BOOLEAN NOT NULL DEFAULT FALSE,

    updated_by BIGINT,

    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    version BIGINT NOT NULL DEFAULT 0,

    CONSTRAINT fk_playback_room
        FOREIGN KEY (room_id)
        REFERENCES rooms(id),

    CONSTRAINT fk_playback_updated_by
        FOREIGN KEY (updated_by)
        REFERENCES users(id),

    CONSTRAINT chk_current_position
        CHECK (current_position >= 0)
);
