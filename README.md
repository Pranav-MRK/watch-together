# WatchTogether 🎬

**A real-time synchronized watch party platform built with Java, Spring Boot and React.**

WatchTogether is a collaborative video-watching platform where users can create public or private watch rooms, invite friends, discover ongoing watch parties, and enjoy shared viewing experiences.

The platform is designed around real-time communication, room-based access control, synchronized playback, and social interaction.

---

## Overview

Watching movies or videos together remotely often requires multiple applications for video playback, communication, and coordination.

WatchTogether aims to bring these experiences together in one platform.

Users can create public watch parties that appear on a discovery dashboard or private rooms accessible through invitation codes. Participants can join rooms, interact with each other, and watch synchronized content.

The long-term vision includes integrated voice and video communication, allowing participants to communicate without leaving the watch party.

## Core Features

### Room Management
- Create public and private watch rooms.
- Generate unique room identifiers.
- Generate invitation codes for private rooms.
- Discover ongoing public watch parties.
- Join public rooms directly from the dashboard.
- Join private rooms using invitation codes.
- Manage room participants and room lifecycle.

### Role-Based Access Control

Each room has its own membership and permission structure.

| Role | Responsibilities |
|---|---|
| Host | Create and manage rooms, control playback, assign moderators and manage participants |
| Moderator | Moderate conversations and manage participants |
| Viewer | Join watch parties, watch content and participate in conversations |

### Real-Time Experience
- Synchronized video playback.
- Real-time messaging.
- Online participant presence.
- Join and leave notifications.
- Playback state recovery after reconnection.

### Privacy and Security
- JWT-based authentication.
- Password hashing using BCrypt.
- Room-specific role-based authorization.
- Private room invitation validation.
- Input validation and centralized exception handling.

> Features listed as planned are part of the target architecture and are not necessarily implemented in the current version.

---

## Technology Stack

| Layer | Technologies |
|---|---|
| Backend | Java, Spring Boot |
| Frontend | React.js, JavaScript, Vite |
| API | RESTful APIs |
| Security | Spring Security, JWT, BCrypt |
| ORM | Spring Data JPA, Hibernate |
| Database | PostgreSQL |
| Database Migration | Flyway |
| Real-Time Communication | Spring WebSocket, STOMP |
| Caching and Messaging | Redis |
| Audio/Video Communication | WebRTC |
| API Testing | Postman |
| Testing | JUnit 5, Mockito |
| Build Tool | Maven |
| Deployment | Docker |

---

## System Architecture

WatchTogether follows a **Modular Monolith Architecture**.

The backend is organized into independent business modules within a single Spring Boot application. This keeps the initial system manageable while maintaining clear separation of responsibilities.

### High-Level Architecture

```mermaid
flowchart TD
    A[React Frontend] -->|REST API| B[Spring Boot Backend]
    A <-->|WebSocket| B

    B --> C[Authentication Module]
    B --> D[User Module]
    B --> E[Room Management Module]
    B --> F[Membership and RBAC]
    B --> G[Playback Module]
    B --> H[Chat Module]

    C --> I[(PostgreSQL)]
    D --> I
    E --> I
    F --> I
    G --> I
    H --> I

    B <--> J[(Redis - Future)]

    A <-->|WebRTC - Future| K[STUN / TURN / SFU Infrastructure]
```

### Backend Module Responsibilities

| Module | Responsibility |
|---|---|
| Authentication | Registration, login, JWT generation and validation |
| User Management | User profiles and account management |
| Room Management | Room creation, discovery, joining and lifecycle |
| Membership | Room membership and role management |
| Playback | Shared playback state and synchronization |
| Chat | Persistent messaging and real-time message delivery |
| WebSocket | Room events and real-time communication |

### Communication Architecture

The application uses two primary communication mechanisms.

**1. REST APIs**

Used for resource-oriented operations:
- User registration and account management.
- Room creation and discovery.
- Room joining and leaving.
- Retrieving room information.
- Fetching chat history.

**2. WebSocket**

Used for persistent, bidirectional communication:
- Playback commands and state updates.
- Real-time chat messages.
- Participant presence events.
- Room notifications.

The server acts as the authoritative source for room permissions and playback state.

---

## Room Architecture and Access Control

WatchTogether supports two room visibility modes.

### Public Rooms

Public rooms are discoverable through the dashboard.

```mermaid
flowchart TD
    A[Host Creates Public Room] --> B[Room Created]
    B --> C[Published on Dashboard]
    C --> D[User Discovers Room]
    D --> E[User Clicks Join]
    E --> F[Validate Capacity and Status]
    F --> G[Add Room Membership]
    G --> H[Join Watch Party]
```

Public room access is available to authenticated users while the room is accepting participants.

### Private Rooms

Private rooms are invitation-based.

```mermaid
flowchart TD
    A[Host Creates Private Room] --> B[Generate Invitation Code]
    B --> C[Share Code with Friends]
    C --> D[Friend Enters Code]
    D --> E[Validate Invitation]
    E --> F{Valid Code?}
    F -->|Yes| G[Create Membership]
    F -->|No| H[Reject Request]
    G --> I[Join Watch Party]
```

Private invitation codes are separate from room identifiers and should be stored securely.

### Room Lifecycle

```mermaid
stateDiagram-v2
    [*] --> WAITING
    WAITING --> LIVE: Host starts party
    LIVE --> ENDED: Host ends party
    WAITING --> ENDED: Host cancels
    ENDED --> [*]
```

---

## Database Architecture

PostgreSQL is used as the primary relational database.

The planned database model consists of the following entities:

| Entity | Responsibility |
|---|---|
| User | Stores user account information |
| Room | Stores room configuration and ownership |
| RoomMember | Stores room membership and roles |
| ChatMessage | Stores persistent room messages |
| PlaybackState | Stores the authoritative playback state |

### Entity Relationships

```mermaid
erDiagram
    USERS ||--o{ ROOMS : creates
    USERS ||--o{ ROOM_MEMBERS : joins
    ROOMS ||--o{ ROOM_MEMBERS : contains
    USERS ||--o{ CHAT_MESSAGES : sends
    ROOMS ||--o{ CHAT_MESSAGES : contains
    ROOMS ||--|| PLAYBACK_STATES : maintains

    USERS {
        bigint id PK
        string username
        string email
        string password
        timestamp created_at
    }

    ROOMS {
        bigint id PK
        string room_code
        bigint host_id FK
        string visibility
        string status
    }

    ROOM_MEMBERS {
        bigint id PK
        bigint room_id FK
        bigint user_id FK
        string role
    }

    CHAT_MESSAGES {
        bigint id PK
        bigint room_id FK
        bigint sender_id FK
        string message
        timestamp created_at
    }

    PLAYBACK_STATES {
        bigint room_id PK
        double current_position
        boolean is_playing
        bigint version
    }
```

Flyway is used for version-controlled database schema migrations, while Hibernate manages ORM operations.

---

## Video Synchronization Design

A central feature of WatchTogether is synchronized video playback.

The Host controls playback, and the backend distributes authoritative playback updates to connected participants.

### Playback Event Flow

```mermaid
sequenceDiagram
    participant H as Host
    participant W as WebSocket Server
    participant P as Playback Service
    participant DB as PostgreSQL
    participant V as Viewers

    H->>W: PLAY / PAUSE / SEEK
    W->>P: Validate command
    P->>P: Verify membership and permissions
    P->>DB: Update playback state
    DB-->>P: Updated state
    P->>W: Broadcast authoritative state
    W-->>V: Playback update
    V->>V: Synchronize video player
```

The playback state includes:
- Current playback position.
- Playing or paused status.
- Last update timestamp.
- State version for handling outdated events.

Clients joining an ongoing room retrieve the latest authoritative playback state.

---

## Future System Design: Audio and Video Communication

An important planned extension is integrated audio and video chat.

Participants will be able to communicate through voice and video without leaving the watch party.

### Proposed Technologies

- **WebRTC:** Peer-to-peer real-time audio and video communication.
- **STUN:** Helps clients discover their public network address.
- **TURN:** Relays media when direct peer-to-peer communication is unavailable.
- **SFU (Selective Forwarding Unit):** Efficiently distributes media streams in multi-participant calls.
- **WebSocket:** Handles signaling, room coordination and call events.

### Proposed Media Architecture

```mermaid
flowchart TD
    A[React Client] <-->|Signaling| B[Spring Boot WebSocket]
    B <--> C[Room Signaling Service]

    A <-->|WebRTC Media| D[STUN / TURN]
    D <--> E[SFU Media Server]

    F[Other Participants] <-->|WebRTC Media| E

    C --> G[(Redis - Future)]
```

### Planned Communication Features

- One-to-one voice calls.
- Group audio conversations.
- Video calls with multiple participants.
- Microphone and camera controls.
- Mute and unmute functionality.
- Participant connection status.
- Screen sharing.
- Call participant management.

**Media architecture decision:** WebSocket will coordinate signaling, but it will not carry the actual audio/video streams. WebRTC will handle media transport. An SFU will be considered for group calls to avoid the scalability limitations of a full mesh peer-to-peer topology.

---

## Scalability and Performance Considerations

The initial implementation uses a single Spring Boot instance.

The architecture can evolve as concurrent room activity increases.

### Planned Scaling Strategy

| Component | Scaling Strategy |
|---|---|
| Backend | Multiple Spring Boot instances |
| Load Distribution | Reverse proxy / Load Balancer |
| Room Presence | Redis |
| Cross-instance Events | Redis Pub/Sub |
| Database | Indexing and query optimization |
| Chat History | Pagination |
| Media Communication | Dedicated SFU infrastructure |
| Observability | Actuator and application metrics |

### Distributed Room Communication

When multiple backend instances are introduced, users in the same room may connect to different instances.

Redis Pub/Sub can distribute room events across these instances.

```mermaid
flowchart TD
    A[React Clients] --> B[Load Balancer]
    B --> C[Spring Boot Instance 1]
    B --> D[Spring Boot Instance 2]
    C <--> E[(Redis Pub/Sub)]
    D <--> E
    C --> F[(PostgreSQL)]
    D --> F
```

This allows room events to reach participants connected to different application instances.

---

## API Design

Base URL: `/api/v1`

### User APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/users` | Register user |
| GET | `/users/{id}` | Get user by ID |
| GET | `/users` | Get all users |
| PUT | `/users/{id}` | Update user |
| DELETE | `/users/{id}` | Delete user |

### Planned Authentication APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/auth/register` | User registration |
| POST | `/auth/login` | User login |
| POST | `/auth/refresh` | Refresh access token |
| POST | `/auth/logout` | Logout |

### Planned Room APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/rooms` | Create room |
| GET | `/rooms/public` | Discover public rooms |
| GET | `/rooms/{id}` | Get room information |
| POST | `/rooms/{id}/join` | Join public room |
| POST | `/rooms/join-private` | Join private room using invitation code |
| POST | `/rooms/{id}/invite-code` | Generate or regenerate invitation code |
| POST | `/rooms/{id}/leave` | Leave room |
| POST | `/rooms/{id}/end` | End room |

---

## Project Structure

```text
watch-together/
│
├── backend/
│   └── src/main/java/com/watch_party/
│       ├── config/
│       ├── controller/
│       ├── dto/
│       ├── entity/
│       ├── repository/
│       └── service/
│
├── frontend/
│   └── src/
│       ├── components/
│       ├── pages/
│       ├── services/
│       ├── hooks/
│       ├── context/
│       └── utils/
│
└── README.md
```

The package structure will expand as the individual business modules are implemented.

---

## Local Development Setup

### Prerequisites

- Java 25 or a compatible supported JDK.
- Maven.
- PostgreSQL.
- Node.js and npm.
- Git.

### Backend Setup

Clone the repository:

```bash
git clone <YOUR_REPOSITORY_URL>
cd watch-together
```

Configure PostgreSQL:

```sql
CREATE DATABASE watch_party;
```

Configure your database environment variables and application properties.

Example:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/watch_party
spring.datasource.username=postgres
spring.datasource.password=${DB_PASSWORD}

spring.jpa.hibernate.ddl-auto=validate

spring.flyway.enabled=true
```

Run the backend:

```bash
./mvnw spring-boot:run
```

### Frontend Setup

```bash
cd frontend

npm install

npm run dev
```

### Health Endpoint

```http
GET http://localhost:8080/api/v1/health
```

---

## Engineering Principles

WatchTogether is being developed with an emphasis on:

- Separation of concerns and modular architecture.
- RESTful API design.
- Secure authentication and authorization.
- Database normalization and transaction management.
- Real-time communication.
- Concurrency and distributed system considerations.
- Maintainable and testable code.
- Scalable system design.

---

## Project Status

The current development focuses on establishing the Spring Boot backend foundation, relational database integration, user management and CRUD APIs.

Room management, role-based access, real-time synchronization, chat and audio/video communication are part of the evolving product architecture.

---

## Future Vision

WatchTogether aims to evolve into a collaborative real-time entertainment platform where users can discover watch parties, watch content together, communicate through voice and video, and build shared viewing experiences.

**Built with Java, Spring Boot and React.**