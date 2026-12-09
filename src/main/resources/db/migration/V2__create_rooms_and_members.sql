CREATE TABLE rooms (
    id BIGSERIAL PRIMARY KEY,

    room_code VARCHAR(20) NOT NULL UNIQUE,

    name VARCHAR(100) NOT NULL,

    host_id BIGINT NOT NULL,

    video_url TEXT,

    visibility VARCHAR(20) NOT NULL,

    status VARCHAR(20) NOT NULL DEFAULT 'WAITING',

    invitation_code_hash VARCHAR(255),

    max_participants INTEGER NOT NULL DEFAULT 10,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_rooms_host
        FOREIGN KEY (host_id)
        REFERENCES users(id),

    CONSTRAINT chk_room_visibility
        CHECK (visibility IN ('PUBLIC', 'PRIVATE')),

    CONSTRAINT chk_room_status
        CHECK (status IN ('WAITING', 'LIVE', 'ENDED')),

    CONSTRAINT chk_room_capacity
        CHECK (max_participants > 0),

    CONSTRAINT chk_private_invitation_code
        CHECK (
            (visibility = 'PRIVATE' AND invitation_code_hash IS NOT NULL)
            OR
            (visibility = 'PUBLIC' AND invitation_code_hash IS NULL)
        )
);

CREATE TABLE room_members (
    id BIGSERIAL PRIMARY KEY,

    room_id BIGINT NOT NULL,

    user_id BIGINT NOT NULL,

    role VARCHAR(20) NOT NULL DEFAULT 'VIEWER',

    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

    joined_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_room_members_room
        FOREIGN KEY (room_id)
        REFERENCES rooms(id),

    CONSTRAINT fk_room_members_user
        FOREIGN KEY (user_id)
        REFERENCES users(id),

    CONSTRAINT uq_room_user
        UNIQUE (room_id, user_id),

    CONSTRAINT chk_room_member_role
        CHECK (role IN ('HOST', 'MODERATOR', 'VIEWER')),

    CONSTRAINT chk_room_member_status
        CHECK (status IN ('ACTIVE', 'LEFT', 'KICKED'))
);

CREATE INDEX idx_rooms_visibility_status
    ON rooms(visibility, status);

CREATE INDEX idx_room_members_user
    ON room_members(user_id);

CREATE INDEX idx_room_members_room_status
    ON room_members(room_id, status);
