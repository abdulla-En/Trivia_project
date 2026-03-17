# Three-Tier Architecture - Running Guide

## Architecture Overview

```
┌──────────────────────────────────────────────────────────────────┐
│                  Lookup Server (Port 9999)                       │
│  - Manages question database                                     │
│  - Serves questions to Game Server                               │
│  - Handles question filtering and retrieval                      │
│  - Main: org.game.lookup.Main                                    │
└──────────────────────────────────────────────────────────────────┘
                              ↑
                              │ Socket Communication
                              │ (Questions)
                              ↓
┌──────────────────────────────────────────────────────────────────┐
│                  Game Server (Port 55555)                        │
│  - Manages game logic and player sessions                        │
│  - Authenticates users                                           │
│  - Manages game rooms and scoring                                │
│  - Communicates with Lookup Server for questions                 │
│  - Main: org.game.server.Main                                    │
└──────────────────────────────────────────────────────────────────┘
                              ↑
                              │ Socket Communication
                              │ (Game Commands)
                              ↓
┌──────────────────────────────────────────────────────────────────┐
│                  Game Client (Interactive)                       │
│  - User interface for game interaction                           │
│  - Sends commands to Game Server                                 │
│  - Displays responses and game state                             │
│  - Main: org.game.client.Main                                    │
└──────────────────────────────────────────────────────────────────┘
```

---

## How to Run (3 Separate Terminals)

### Terminal 1: Start Lookup Server

```bash
mvn exec:java -Dexec.mainClass="org.game.lookup.Main"
```

**Expected Output:**
```
Lookup Server is starting...
Initializing Lookup Server services...
Loaded 10 questions from src/main/java/org/game/lookup/data/questions.json
Lookup Server services initialized successfully
Lookup Server listening on port 9999
```

### Terminal 2: Start Game Server

```bash
mvn exec:java -Dexec.mainClass="org.game.server.Main"
```

**Expected Output:**
```
Server is starting...
Initializing Game Server services...
Connected to Lookup Server at localhost:9999
Users persisted to data/users.json
Score records persisted to data/scores.json
Game Server services initialized successfully
Server listening on port 55555
```

### Terminal 3: Start Game Client

```bash
mvn exec:java -Dexec.mainClass="org.game.client.Main"
```

**Expected Output:**
```
Connected to Game Server at localhost:55555

=== Game Client Commands ===
REGISTER|name|username|password - Register new user
LOGIN|username|password - Login to game
JOIN_PUBLIC_ROOM - Join a public game room
ANSWER|A - Submit answer (A, B, C, or D)
LEADERBOARD - View top 100 players
STATS|username - View player statistics
HELP - Show this help menu
EXIT - Disconnect and exit
============================

>
```

---

## Client Commands

### 1. Register a New User

```
> REGISTER|Alice|alice_player|password123
✓ Registration successful|alice_player
```

### 2. Login

```
> LOGIN|alice_player|password123
✓ Login successful|sessionId|alice_player|Player
```

### 3. Join a Game Room

```
> JOIN_PUBLIC_ROOM
✓ Joined room|roomId|A
```

### 4. Submit an Answer

```
> ANSWER|A
✓ Answer submitted
```

### 5. View Leaderboard

```
> LEADERBOARD
✓ Leaderboard|player1:500,player2:450,player3:400
```

### 6. View Player Statistics

```
> STATS|alice_player
✓ Stats|alice_player|5|250|50.00
```

### 7. Get Help

```
> HELP
=== Game Client Commands ===
...
```

### 8. Exit

```
> EXIT
Disconnected from Game Server
```

---

## Communication Flow

### Question Retrieval Flow

```
1. Game Client sends: ANSWER|A
2. Game Server receives answer
3. Game Server needs next question
4. Game Server connects to Lookup Server
5. Game Server sends: GET_RANDOM_QUESTION
6. Lookup Server retrieves question from JSON
7. Lookup Server sends: 200|{question JSON}
8. Game Server parses question
9. Game Server continues game logic
```

### Lookup Server Commands

**From Game Server to Lookup Server:**

| Command | Format | Response |
|---------|--------|----------|
| GET_RANDOM_QUESTION | `GET_RANDOM_QUESTION` | `200\|{question JSON}` |
| GET_RANDOM_QUESTION_BY_FILTER | `GET_RANDOM_QUESTION_BY_FILTER\|filterType\|value` | `200\|{question JSON}` |
| GET_RANDOM_QUESTION_BY_BOTH | `GET_RANDOM_QUESTION_BY_BOTH\|category\|difficulty` | `200\|{question JSON}` |
| GET_ALL_QUESTIONS | `GET_ALL_QUESTIONS` | `200\|[{question JSON}, ...]` |
| GET_CATEGORIES | `GET_CATEGORIES` | `200\|["Science", "History", ...]` |
| GET_DIFFICULTIES | `GET_DIFFICULTIES` | `200\|["Easy", "Medium", "Hard"]` |

---

## Pre-loaded Sample Users

- **admin_user** / password: `admin123` (Admin role)
- **player1** / password: `player123` (Player role)
- **player2** / password: `player123` (Player role)

---

## Sample Game Session

```
Terminal 3 (Client):
> REGISTER|Bob|bob_player|pass123
✓ Registration successful|bob_player

> LOGIN|bob_player|pass123
✓ Login successful|sessionId123|bob_player|Player

> JOIN_PUBLIC_ROOM
✓ Joined room|room-uuid|A

> ANSWER|B
✓ Answer submitted

> LEADERBOARD
✓ Leaderboard|bob_player:10,alice_player:0

> STATS|bob_player
✓ Stats|bob_player|1|10|10.00

> EXIT
Disconnected from Game Server
```

---

## Troubleshooting

### Lookup Server Connection Failed

**Error:**
```
Failed to connect to Lookup Server: Connection refused
Make sure Lookup Server is running on port 9999
```

**Solution:**
- Start Lookup Server first in Terminal 1
- Verify it's listening on port 9999
- Check firewall settings

### Game Server Connection Failed (from Client)

**Error:**
```
Failed to connect to Game Server: Connection refused
Make sure Game Server is running on port 55555
```

**Solution:**
- Start Game Server in Terminal 2
- Verify it's listening on port 55555
- Ensure Lookup Server is running first

### Port Already in Use

**Error:**
```
Address already in use
```

**Solution:**
```bash
# Find process using port
lsof -i :9999  # Lookup Server
lsof -i :55555 # Game Server

# Kill the process
kill -9 <PID>
```

### Build Errors

```bash
# Clean and rebuild
mvn clean compile

# Run tests
mvn test
```

---

## Architecture Benefits

1. **Separation of Concerns**
   - Lookup Server: Question management
   - Game Server: Game logic and authentication
   - Client: User interface

2. **Scalability**
   - Multiple Game Servers can connect to one Lookup Server
   - Multiple Clients can connect to one Game Server
   - Easy to add more Lookup Servers for load balancing

3. **Maintainability**
   - Each component has a single responsibility
   - Easy to update or replace components
   - Clear communication protocols

4. **Testability**
   - Each component can be tested independently
   - Mock servers can be created for testing
   - Clear interfaces between components

---

## Quick Start (Copy-Paste)

**Terminal 1:**
```bash
mvn exec:java -Dexec.mainClass="org.game.lookup.Main"
```

**Terminal 2:**
```bash
mvn exec:java -Dexec.mainClass="org.game.server.Main"
```

**Terminal 3:**
```bash
mvn exec:java -Dexec.mainClass="org.game.client.Main"
```

Then in Terminal 3:
```
> REGISTER|TestUser|testuser|pass123
> LOGIN|testuser|pass123
> JOIN_PUBLIC_ROOM
> ANSWER|A
> LEADERBOARD
> EXIT
```

---

**System Ready with 3-Tier Architecture!** ✓
