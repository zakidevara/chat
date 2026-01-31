# 💬 Real-Time Chat Application

A real-time chat application built with Spring Boot and WebSocket that supports public broadcasting, private messaging, and group chats.

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.2-green)
![WebSocket](https://img.shields.io/badge/WebSocket-STOMP-blue)

## ✨ Features

- **Public Chat**: Broadcast messages to all connected users
- **Private Messaging**: Send direct messages to specific users
- **Group Chat**: Create groups, add members, and chat privately within groups
- **Real-time Communication**: Instant message delivery using WebSocket
- **User Presence**: See when users join or leave the chat
- **Online User List**: View all currently connected users
- **Modern UI**: Clean, responsive interface with tab-based navigation

## 🛠️ Tech Stack

### Backend
| Technology | Purpose |
|------------|---------|
| **Java 21** | Programming language |
| **Spring Boot 4.0.2** | Application framework |
| **Spring WebSocket** | WebSocket support with STOMP protocol |
| **SockJS** | WebSocket fallback for browsers without native support |
| **Gradle** | Build automation tool |

### Frontend
| Technology | Purpose |
|------------|---------|
| **HTML5/CSS3** | Structure and styling |
| **JavaScript (Vanilla)** | Client-side logic |
| **STOMP.js** | STOMP messaging protocol client |
| **SockJS Client** | WebSocket connection with fallback |

## 📁 Project Structure

```
chat/
├── src/
│   └── main/
│       ├── java/com/devara/chat/
│       │   ├── ChatApplication.java        # Spring Boot entry point
│       │   ├── config/
│       │   │   └── WebSocketConfig.java    # WebSocket configuration
│       │   ├── controller/
│       │   │   └── ChatController.java     # Message handling endpoints
│       │   ├── model/
│       │   │   ├── ChatMessage.java        # Message data model
│       │   │   ├── ChatGroup.java          # Group data model
│       │   │   └── GroupMessage.java       # Group message data model
│       │   └── service/
│       │       └── GroupService.java       # Group management service
│       └── resources/
│           ├── application.properties      # App configuration
│           └── static/
│               └── index.html              # Frontend UI
├── build.gradle                            # Gradle build config
└── README.md
```

## 🚀 Getting Started

### Prerequisites

- Java 21 or higher
- Gradle (or use the included wrapper)

### Installation

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd chat
   ```

2. **Build the project**
   ```bash
   ./gradlew build        # Linux/Mac
   gradlew.bat build      # Windows
   ```

3. **Run the application**
   ```bash
   ./gradlew bootRun      # Linux/Mac
   gradlew.bat bootRun    # Windows
   ```

4. **Open in browser**
   ```
   http://localhost:8080
   ```

## 📖 How to Use

### Joining the Chat
1. Open `http://localhost:8080` in your browser
2. Enter your username and click "Join Chat"
3. You'll be connected to the chat room

### Public Chat
1. Stay on the **Public** tab (default)
2. Type your message and press Enter or click Send
3. All connected users will see your message

### Private Messaging
1. Switch to the **Private** tab
2. Select a user from the online users list
3. Type your message and send
4. Only you and the selected user will see the message

### Group Chat
1. Switch to the **Groups** tab
2. Click **+ New** to create a new group
3. Enter a group name and select members to add
4. Click **Create Group**
5. Select the group from the list to start chatting
6. All group members will receive messages sent to the group
7. Click **ℹ️ Info** to view members, add more members, or leave the group

### Testing Private Messages
Open multiple browser tabs/windows with different usernames to test private messaging between users.

## ⚙️ How It Works

### Architecture Overview

```
┌─────────────┐         WebSocket/STOMP          ┌─────────────┐
│   Client 1  │◄──────────────────────────────►│             │
├─────────────┤                                  │   Spring    │
│   Client 2  │◄──────────────────────────────►│    Boot     │
├─────────────┤                                  │   Server    │
│   Client N  │◄──────────────────────────────►│             │
└─────────────┘                                  └─────────────┘
```

### WebSocket Connection Flow

1. **Client connects** to `/ws-chat` endpoint using SockJS
2. **STOMP protocol** is used over WebSocket for message framing
3. **Subscriptions** are established:
   - `/topic/public` - for public messages
   - `/user/{username}/queue/private` - for private messages

### Message Flow

#### Public Messages
```
Client → /app/chat.sendMessage → Server → /topic/public → All Clients
```

#### Private Messages
```
Client → /app/chat.sendPrivateMessage → Server → /user/{recipient}/queue/private → Recipient
                                              └→ /user/{sender}/queue/private → Sender
```

#### Group Messages
```
Client → /app/chat.group → Server → /user/{member1}/queue/groups → Member 1
                                 └→ /user/{member2}/queue/groups → Member 2
                                 └→ /user/{memberN}/queue/groups → Member N
```

### Key Components

#### WebSocketConfig.java
Configures the WebSocket message broker:
- **STOMP Endpoints**: `/ws-chat` - where clients connect
- **Message Broker**: Enables `/topic` (broadcast) and `/queue` (point-to-point)
- **User Destination Prefix**: `/user` - for user-specific destinations
- **Application Prefix**: `/app` - for messages sent from client to server

#### ChatController.java
Handles incoming messages:
- `@MessageMapping("/chat.sendMessage")` - Public messages
- `@MessageMapping("/chat.addUser")` - User join notifications
- `@MessageMapping("/chat.sendPrivateMessage")` - Private messages
- `@MessageMapping("/chat.group")` - Group operations (create, add members, send message)

Uses `SimpMessagingTemplate` to send targeted messages to specific users.

#### GroupService.java
Manages group operations:
- Create groups with initial members
- Add/remove members from groups
- Get user's groups
- Verify group membership

#### ChatGroup.java
Group data model with:
- `id` - Unique group identifier
- `name` - Group display name
- `creator` - User who created the group
- `members` - Set of usernames in the group
- `createdAt` - Creation timestamp

#### GroupMessage.java
Group message model with:
- `action` - Operation type (CREATE, ADD_MEMBERS, SEND_MESSAGE, LEAVE)
- `groupId` - Target group ID
- `groupName` - Group display name
- `sender` - Message sender
- `content` - Message content
- `members` - List of members (for create/add operations)

#### ChatMessage.java
Data model with:
- `sender` - Who sent the message
- `recipient` - Who should receive (for private messages)
- `content` - The message text
- `timestamp` - When the message was sent
- `type` - Message type (CHAT, JOIN, LEAVE, PRIVATE)

### Message Types

| Type | Description |
|------|-------------|
| `CHAT` | Regular public message |
| `JOIN` | User joined notification |
| `LEAVE` | User left notification |
| `PRIVATE` | Private direct message |

### Group Actions

| Action | Description |
|--------|-------------|
| `CREATE` | Create a new group |
| `ADD_MEMBERS` | Add members to existing group |
| `REMOVE_MEMBER` | Remove a member from group |
| `LEAVE` | Leave a group |
| `SEND_MESSAGE` | Send message to group |

## 🔧 Configuration

### Server Port
Edit `src/main/resources/application.properties`:
```properties
server.port=8080
```

### Allowed Origins
Edit `WebSocketConfig.java` to restrict CORS:
```java
registry.addEndpoint("/ws-chat")
    .setAllowedOriginPatterns("http://localhost:*")
    .withSockJS();
```

## 📝 API Reference

### WebSocket Endpoints

| Endpoint | Direction | Description |
|----------|-----------|-------------|
| `/ws-chat` | Connect | WebSocket connection endpoint |
| `/app/chat.sendMessage` | Client → Server | Send public message |
| `/app/chat.addUser` | Client → Server | Join chat notification |
| `/app/chat.sendPrivateMessage` | Client → Server | Send private message |
| `/app/chat.group` | Client → Server | Group operations |
| `/topic/public` | Server → Client | Receive public messages |
| `/user/{username}/queue/private` | Server → Client | Receive private messages |
| `/user/{username}/queue/groups` | Server → Client | Receive group messages |

### REST Endpoints

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/api/groups/{username}` | GET | Get all groups for a user |
| `/api/group/{groupId}` | GET | Get group details |

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📄 License

This project is open source and available under the [MIT License](LICENSE).
