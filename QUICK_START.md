# Quick Start Guide - Multiplayer Trivia System

## 🚀 Get Started in 5 Minutes

### Prerequisites
- Java 17+
- Maven 3.6+

### Step 1: Build the Project
```bash
mvn clean compile
```

### Step 2: Start the Services

**Terminal 1 - Lookup Server (Port 9999)**:
```bash
java -cp target/classes org.game.lookup.Main
```

**Terminal 2 - Game Server (Port 55555)**:
```bash
java -cp target/classes org.game.server.GameServer
```

**Terminal 3 - Game Client**:
```bash
java -cp target/classes org.game.client.Main
```

### Step 3: Play the Game

**Register a new user**:
```
REGISTER John john_doe password123
```

**Login**:
```
LOGIN john_doe password123
```

**Join a public room** (auto-starts with 2+ players):
```
JOIN_PUBLIC_ROOM
```

**Answer a question**:
```
ANSWER B
```

**View leaderboard**:
```
LEADERBOARD
```

**View your stats**:
```
STATS
```

**Disconnect**:
```
-
```

---

## 🎮 Game Modes

### Single-Player
- Solo games with individual scoring
- No team assignment
- Immediate start

### Team-Based
- Competitive games with auto-balanced teams
- Team A vs Team B
- Both individual and team scoring

### Public Room (Auto-Start)
- Automatic matchmaking
- Starts when 2+ players join
- Random team assignment

---

## 📊 Game Rules

- **Total Rounds**: 10
- **Points per Correct Answer**: 10
- **Round Duration**: 30 seconds
- **Team Size**: Max 5 players per team
- **Answers**: A, B, C, or D

---

## 📁 Data Files

All data is persisted in the `data/` folder:
- `users.json` - User accounts
- `questions.json` - Question bank
- `scores.json` - Game scores

---

## 🧪 Run Tests

```bash
mvn test
```

All 100+ tests should pass.

---

## 📝 Example Game Session

```
# Terminal 1: Lookup Server
$ java -cp target/classes org.game.lookup.Main
Lookup Server started on port 9999

# Terminal 2: Game Server
$ java -cp target/classes org.game.server.GameServer
Game Server started on port 55555

# Terminal 3: Game Client
$ java -cp target/classes org.game.client.Main
Connected to Game Server

# Player 1
REGISTER Alice alice password
201|Registration successful|alice

LOGIN alice password
200|Login successful|session-id-1|alice|PLAYER

JOIN_PUBLIC_ROOM
200|Joined room|room-id|A

# Player 2 (in another client)
REGISTER Bob bob password
201|Registration successful|bob

LOGIN bob password
200|Login successful|session-id-2|bob|PLAYER

JOIN_PUBLIC_ROOM
200|Joined room|room-id|B
# Game auto-starts here!

# Both players answer
ANSWER B
200|Answer submitted

# After 10 rounds, game ends
# View results
LEADERBOARD
200|Leaderboard|alice:85,bob:75

STATS
200|Stats|alice|1|85|85.00
```

---

## 🔧 Troubleshooting

### Port Already in Use
- Lookup Server: Change port in `LookupServer.java` (line with `9999`)
- Game Server: Change port in `GameServer.java` (line with `55555`)

### Connection Refused
- Ensure Lookup Server is running before Game Server
- Ensure Game Server is running before Game Client

### No Questions Available
- Check `data/questions.json` exists and has questions
- Lookup Server loads questions on startup

### Tests Failing
- Ensure all dependencies are installed: `mvn clean install`
- Run with: `mvn test`

---

## 📚 Documentation

- `ARCHITECTURE_COMPLETE.md` - System architecture
- `GAME_MODES_COMPLETION.md` - Game modes details
- `TA_DELIVERY_SUMMARY.md` - Delivery summary
- `FINAL_DELIVERY_CHECKLIST.md` - Complete checklist

---

## ✅ What's Implemented

- ✅ User registration and login
- ✅ Session-based authentication
- ✅ Single-player mode
- ✅ Team-based mode
- ✅ Public room auto-start
- ✅ Question management
- ✅ Score tracking
- ✅ Leaderboard
- ✅ Player statistics
- ✅ Thread-safe operations
- ✅ 100+ unit tests

---

## 🎯 Next Steps

1. Build: `mvn clean compile`
2. Test: `mvn test`
3. Run: Start services in 3 terminals
4. Play: Register, login, join room, answer questions
5. Evaluate: Check leaderboard and stats

**Ready to go!** 🚀
