# Game Modes Analysis

## Current Implementation Status

### ✓ Partially Implemented

The current GameManager has **only ONE game mode fully implemented**:

---

## 1. Team-Based Mode ✓ (FULLY IMPLEMENTED)

### What's Implemented:
- ✓ Two teams (Team A and Team B)
- ✓ Automatic team balancing (max 5 players per team)
- ✓ Team score tracking
- ✓ Individual player scores
- ✓ Round-based scoring (10 points per correct answer)
- ✓ Team rebalancing when players disconnect

### Code Location:
- `GameManager.joinRoom()` - Team assignment logic
- `GameManager.evaluateAnswers()` - Team score calculation
- `GameManager.rebalanceTeams()` - Team balancing

### How It Works:
```java
// When player joins
if (teamACount > teamBCount) {
    assignedTeam = "B";  // Balance to Team B
} else {
    assignedTeam = "A";  // Balance to Team A
}
```

---

## 2. Single Player Mode ✗ (NOT IMPLEMENTED)

### What's Missing:
- ✗ No single-player game logic
- ✗ No solo scoring mechanism
- ✗ No single-player room creation
- ✗ No AI opponents
- ✗ No difficulty progression

### What Would Be Needed:
```java
// Pseudo-code for Single Player Mode
public void createSinglePlayerRoom(String username) {
    GameRoom room = new GameRoom(roomId, username, "SINGLE_PLAYER");
    // No teams, just individual player
    // Questions served one by one
    // Score based on speed and accuracy
}
```

---

## 3. Random Matchmaking (Public) ✗ (PARTIALLY IMPLEMENTED)

### What's Implemented:
- ✓ Public room creation
- ✓ Players can join public rooms
- ✓ Team balancing in public rooms

### What's Missing:
- ✗ No automatic matchmaking algorithm
- ✗ No skill-based pairing
- ✗ No ELO rating system
- ✗ No queue system
- ✗ No waiting time management
- ✗ No auto-start when enough players join

### Current Implementation:
```java
// Current: Simple public room
public String createRoom(String ownerId, String roomType) {
    // roomType can be "PUBLIC" or "PRIVATE"
    // But no matchmaking logic
}

// Current: Manual join
public JoinResponse joinRoom(String roomId, String username) {
    // Player manually joins specific room
    // No automatic matching
}
```

### What Would Be Needed:
```java
// Pseudo-code for Random Matchmaking
public String findMatchmakingRoom(String username, String skillLevel) {
    // 1. Check if waiting room exists for skill level
    // 2. If yes, add player to that room
    // 3. If room has 4+ players, auto-start game
    // 4. If no, create new waiting room
    // 5. Return room ID
}
```

---

## Summary Table

| Game Mode | Status | Implementation | Notes |
|-----------|--------|-----------------|-------|
| **Team-Based** | ✓ Complete | Full | 2 teams, auto-balancing, team scoring |
| **Single Player** | ✗ Missing | 0% | No solo logic, no AI |
| **Random Matchmaking** | ⚠ Partial | 30% | Public rooms exist, but no auto-matching |

---

## What's Currently Working

### Team-Based Game Flow:
```
1. Player 1 creates room (Team A)
2. Player 2 joins → Team B (balanced)
3. Player 3 joins → Team A (balanced)
4. Game starts with 2v1 teams
5. Questions served to all players
6. Answers evaluated per team
7. Scores tracked per team and player
8. Game ends after 10 rounds
9. Scores persisted to database
```

---

## What Needs to Be Implemented

### 1. Single Player Mode
- Create single-player room type
- Remove team logic for solo games
- Track individual score only
- Optional: Add difficulty levels
- Optional: Add time-based scoring

### 2. Random Matchmaking
- Create matchmaking queue
- Implement skill-based pairing (optional)
- Auto-start game when enough players join
- Waiting room management
- Timeout handling for inactive players

---

## Recommended Implementation Order

### Phase 1 (Quick Win):
1. Add Single Player mode
   - Simplest to implement
   - No team logic needed
   - Just individual scoring

### Phase 2 (Medium Effort):
2. Add Random Matchmaking
   - Create matchmaking queue
   - Auto-start logic
   - Waiting room management

### Phase 3 (Advanced):
3. Add Skill-Based Matching
   - ELO rating system
   - Skill-based pairing
   - Ranked mode

---

## Code Changes Needed

### For Single Player Mode:
```java
// In GameManager
public String createSinglePlayerRoom(String username) {
    String roomId = UUID.randomUUID().toString();
    GameRoom room = new GameRoom(roomId, username, "SINGLE_PLAYER");
    rooms.put(roomId, room);
    return roomId;
}

// In GameRoom
public boolean isSinglePlayer() {
    return "SINGLE_PLAYER".equals(roomType);
}

// In evaluateAnswers()
if (room.isSinglePlayer()) {
    // Single player scoring logic
} else {
    // Team-based scoring logic
}
```

### For Random Matchmaking:
```java
// In GameManager
private Queue<String> matchmakingQueue = new ConcurrentLinkedQueue<>();

public String findOrCreateMatchmakingRoom(String username) {
    // Check if waiting room exists
    GameRoom waitingRoom = rooms.values().stream()
        .filter(r -> "PUBLIC".equals(r.getRoomType()) && "Waiting".equals(r.getState()))
        .filter(r -> r.getPlayerCount() < 4)
        .findFirst()
        .orElse(null);
    
    if (waitingRoom != null) {
        joinRoom(waitingRoom.getRoomId(), username);
        
        // Auto-start if 4 players
        if (waitingRoom.getPlayerCount() >= 4) {
            startGame(waitingRoom.getRoomId());
        }
        
        return waitingRoom.getRoomId();
    } else {
        // Create new waiting room
        return createRoom(username, "PUBLIC");
    }
}
```

---

## Current Client Commands

The client currently only supports:
```
JOIN_PUBLIC_ROOM  // Joins hardcoded public room
```

### What's Missing:
- No command to create single-player game
- No command to find matchmaking
- No command to list available rooms
- No command to join specific room by ID

### Recommended New Commands:
```
CREATE_SINGLE_PLAYER_ROOM
FIND_MATCHMAKING_ROOM
LIST_AVAILABLE_ROOMS
JOIN_ROOM|roomId
```

---

## Conclusion

**Current Status: 1 out of 3 game modes fully implemented**

- ✓ **Team-Based**: Fully working with auto-balancing
- ✗ **Single Player**: Not implemented
- ⚠ **Random Matchmaking**: Partially implemented (rooms exist, but no auto-matching)

**Recommendation**: Implement Single Player mode first (easiest), then add proper Random Matchmaking with auto-start logic.

---

## Files to Modify

1. `GameManager.java` - Add new game mode methods
2. `GameRoom.java` - Add game mode checks
3. `ClientHandler.java` - Add new commands
4. `GameClient.java` - Add new UI commands

**Estimated Implementation Time**:
- Single Player: 1-2 hours
- Random Matchmaking: 2-3 hours
- Skill-Based Matching: 3-4 hours
