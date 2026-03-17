# Multiplayer Trivia System - Running Guide

## Project Structure Analysis

### Essential Files & Directories ✓
- **src/main/java/org/game/** - All production code (KEEP)
- **src/test/java/org/game/** - All unit tests (KEEP)
- **data/** - JSON persistence files (KEEP)
- **pom.xml** - Maven configuration with dependencies (KEEP)
- **.kiro/specs/** - Specification documents (KEEP for reference)

### Deleted Useless Files & Directories ✓
- ✓ **src/main/java/org/game/client/Main.java** - No implementation (DELETED)
- ✓ **src/main/java/org/game/lookup/Main.java** - No implementation (DELETED)
- ✓ **src/main/java/org/game/lookup/exception/LookupServerException.java** - Unused (DELETED)

### Optional Files & Directories (can delete)
- **IMPLEMENTATION_COMPLETE.md** - Old documentation (CAN DELETE)
- **.idea/** - IntelliJ IDE settings (CAN DELETE - auto-generated)
- **.vscode/** - VS Code settings (CAN DELETE - auto-generated)
- **.git/** - Git history (KEEP if using version control)
- **target/** - Compiled output (AUTO-GENERATED - can delete, will rebuild)

---

## How to Run the System

### Prerequisites
- Java 11+ installed
- Maven installed
- Terminal/Command Prompt access

### Step 1: Build the Project

```bash
mvn clean compile
```

This will:
- Download all dependencies (bcrypt, Gson, JUnit 5)
- Compile all source code
- Verify no compilation errors

### Step 2: Run All Tests

```bash
mvn test
```

This will run 100+ unit tests across all modules:
- User Management (18 tests)
- Authentication Service (40 tests)
- Question Management (15 tests)
- Score Tracking (tests)

### Step 3: Start the Game Server

```bash
mvn exec:java -Dexec.mainClass="org.game.server.Main"
```

The server will:
- Initialize all services (UserRepository, AuthService, QuestionRepository, GameManager, ScoreRepository)
- Load data from JSON files (data/users.json, data/scores.json, src/main/java/org/game/lookup/data/questions.json)
- Listen on port 55555
- Accept client connections

**Expected Output:**
```
Initializing services...
Users persisted to data/users.json
Questions persisted to src/main/java/org/game/lookup/data/questions.json
Score records persisted to data/scores.json
Services initialized successfully
Server listening on port 55555
```

### Step 4: Connect a Client (in another terminal)

Use telnet or netcat to connect:

```bash
telnet localhost 55555
```

Or with netcat:
```bash
nc localhost 55555
```

### Step 5: Send Commands

Once connected, send commands (one per line):

**Register a new user:**
```
REGISTER|John|john_player|password123
```

**Login:**
```
LOGIN|john_player|password123
```

**Join a public game room:**
```
JOIN_PUBLIC_ROOM
```

**Submit an answer:**
```
ANSWER|A
```

**View leaderboard:**
```
LEADERBOARD
```

**View player stats:**
```
STATS|john_player
```

**Disconnect:**
```
-
```

---

## Command Reference

### Authentication Commands

| Command | Format | Response |
|---------|--------|----------|
| REGISTER | `REGISTER\|name\|username\|password` | `201\|Registration successful\|username` |
| LOGIN | `LOGIN\|username\|password` | `200\|Login successful\|sessionId\|username\|role` |

### Game Commands (require authentication)

| Command | Format | Response |
|---------|--------|----------|
| JOIN_PUBLIC_ROOM | `JOIN_PUBLIC_ROOM` | `200\|Joined room\|roomId\|team` |
| ANSWER | `ANSWER\|A` (or B, C, D) | `200\|Answer submitted` |
| LEADERBOARD | `LEADERBOARD` | `200\|Leaderboard\|user1:score1,user2:score2,...` |
| STATS | `STATS\|username` | `200\|Stats\|username\|games\|totalScore\|avgScore` |
| DISCONNECT | `-` | Connection closed |

---

## Sample Data

### Pre-loaded Users (data/users.json)
- **admin_user** / password: `admin123` (Admin role)
- **player1** / password: `player123` (Player role)
- **player2** / password: `player123` (Player role)

### Sample Questions
10 questions across multiple categories:
- Science (Easy, Medium, Hard)
- History (Easy, Medium, Hard)
- Geography (Easy, Medium, Hard)
- Sports (Easy, Medium)

---

## Architecture Overview

```
┌─────────────────────────────────────────────────────────────┐
│                     Game Server (Port 55555)                │
├─────────────────────────────────────────────────────────────┤
│                                                               │
│  ┌──────────────────────────────────────────────────────┐   │
│  │              ClientHandler (per connection)          │   │
│  │  - Handles LOGIN, REGISTER, JOIN_PUBLIC_ROOM, etc   │   │
│  │  - Manages session state and authentication gate     │   │
│  └──────────────────────────────────────────────────────┘   │
│                           ↓                                   │
│  ┌──────────────────────────────────────────────────────┐   │
│  │              AuthService                             │   │
│  │  - User authentication with bcrypt hashing          │   │
│  │  - Session management with UUID tokens              │   │
│  └──────────────────────────────────────────────────────┘   │
│                           ↓                                   │
│  ┌──────────────────────────────────────────────────────┐   │
│  │              GameManager                             │   │
│  │  - Room creation and player management              │   │
│  │  - Team balancing (max 5 per team)                  │   │
│  │  - Game logic and scoring (10 pts per correct)      │   │
│  └──────────────────────────────────────────────────────┘   │
│                           ↓                                   │
│  ┌──────────────────────────────────────────────────────┐   │
│  │              Repositories (JSON Persistence)         │   │
│  │  - UserRepository (users.json)                       │   │
│  │  - QuestionRepository (questions.json)              │   │
│  │  - ScoreRepository (scores.json)                    │   │
│  └──────────────────────────────────────────────────────┘   │
│                                                               │
└─────────────────────────────────────────────────────────────┘
```

---

## Troubleshooting

### Port Already in Use
If port 55555 is already in use:
```bash
# Find process using port 55555
lsof -i :55555  # macOS/Linux
netstat -ano | findstr :55555  # Windows

# Kill the process or change port in GameServer.java
```

### Maven Not Found
```bash
# Install Maven or add to PATH
# macOS: brew install maven
# Windows: Download from https://maven.apache.org/download.cgi
```

### Tests Failing
```bash
# Run tests with verbose output
mvn test -X

# Run specific test
mvn test -Dtest=UserTest
```

### Connection Refused
- Ensure server is running: `mvn exec:java -Dexec.mainClass="org.game.server.Main"`
- Check firewall settings
- Verify port 55555 is accessible

---

## Development Notes

### Adding New Features
1. Update spec files in `.kiro/specs/`
2. Implement in `src/main/java/org/game/`
3. Add tests in `src/test/java/org/game/`
4. Run `mvn test` to verify
5. Update `steps.readme` with changes

### Code Organization
- **auth/** - Authentication and session management
- **user/** - User model and persistence
- **question/** - Question model and retrieval
- **room/** - Game room and player management
- **score/** - Score tracking and leaderboard
- **server/** - Server and client handler
- **lookup/** - Question lookup service

### Dependencies
- **bcrypt** (0.4) - Password hashing
- **gson** (2.8.9) - JSON serialization
- **junit-jupiter** (5.9.2) - Unit testing

---

## Next Steps (Optional Enhancements)

1. **Implement Client Application** - CLI or GUI client
2. **Add Game Timer** - Round-based timing
3. **Implement Admin Commands** - Monitoring and management
4. **Add Persistence for Game State** - Save ongoing games
5. **Deploy to Production** - Docker containerization
6. **Add WebSocket Support** - Real-time updates
7. **Implement Matchmaking** - Skill-based pairing

---

## Quick Start (TL;DR)

```bash
# Terminal 1: Build and run server
mvn clean compile
mvn exec:java -Dexec.mainClass="org.game.server.Main"

# Terminal 2: Connect client
telnet localhost 55555

# Terminal 2: Send commands
REGISTER|Alice|alice|pass123
LOGIN|alice|pass123
JOIN_PUBLIC_ROOM
ANSWER|A
LEADERBOARD
```

---

**System Ready to Run!** ✓
