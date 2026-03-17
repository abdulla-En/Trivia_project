# Admin Panel Implementation Guide

## Overview

This guide provides step-by-step instructions to implement the missing Admin Panel feature.

**Estimated Time**: 2-3 hours
**Difficulty**: Medium
**Priority**: Medium (Optional for core assignment)

---

## Requirements

The admin panel should display:
1. Total players connected
2. Player with the most wins
3. Total questions played
4. Highest score ever recorded

---

## Implementation Steps

### Step 1: Add Admin Role to User Model

**File**: `src/main/java/org/game/user/model/User.java`

```java
public class User {
    private String id;
    private String name;
    private String username;
    private String passwordHash;
    private String role; // "PLAYER" or "ADMIN"
    private long createdAt;

    // Constructor
    public User(String id, String name, String username, String passwordHash, String role) {
        this.id = id;
        this.name = name;
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role != null ? role : "PLAYER";
        this.createdAt = System.currentTimeMillis();
    }

    // Getters
    public String getRole() { return role; }
    public boolean isAdmin() { return "ADMIN".equals(role); }
    
    // ... other methods
}
```

### Step 2: Create Admin Statistics Model

**File**: `src/main/java/org/game/admin/model/AdminStatistics.java`

```java
package org.game.admin.model;

public class AdminStatistics {
    private int totalPlayersConnected;
    private String playerWithMostWins;
    private int totalQuestionsPlayed;
    private int highestScoreEverRecorded;

    public AdminStatistics(int totalPlayersConnected, String playerWithMostWins, 
                          int totalQuestionsPlayed, int highestScoreEverRecorded) {
        this.totalPlayersConnected = totalPlayersConnected;
        this.playerWithMostWins = playerWithMostWins;
        this.totalQuestionsPlayed = totalQuestionsPlayed;
        this.highestScoreEverRecorded = highestScoreEverRecorded;
    }

    // Getters
    public int getTotalPlayersConnected() { return totalPlayersConnected; }
    public String getPlayerWithMostWins() { return playerWithMostWins; }
    public int getTotalQuestionsPlayed() { return totalQuestionsPlayed; }
    public int getHighestScoreEverRecorded() { return highestScoreEverRecorded; }
}
```

### Step 3: Create Admin Service

**File**: `src/main/java/org/game/admin/service/AdminService.java`

```java
package org.game.admin.service;

import org.game.admin.model.AdminStatistics;
import org.game.score.repository.ScoreRepository;
import org.game.score.repository.ScoreRepository.PlayerStatistics;
import org.game.user.repository.UserRepository;

import java.util.List;

public class AdminService {
    private UserRepository userRepository;
    private ScoreRepository scoreRepository;

    public AdminService(UserRepository userRepository, ScoreRepository scoreRepository) {
        this.userRepository = userRepository;
        this.scoreRepository = scoreRepository;
    }

    /**
     * Gets admin statistics.
     */
    public AdminStatistics getStatistics() {
        int totalPlayersConnected = getTotalPlayersConnected();
        String playerWithMostWins = getPlayerWithMostWins();
        int totalQuestionsPlayed = getTotalQuestionsPlayed();
        int highestScoreEverRecorded = getHighestScoreEverRecorded();

        return new AdminStatistics(totalPlayersConnected, playerWithMostWins, 
                                  totalQuestionsPlayed, highestScoreEverRecorded);
    }

    /**
     * Gets total players connected (from user repository).
     */
    private int getTotalPlayersConnected() {
        return userRepository.getAllUsers().size();
    }

    /**
     * Gets player with most wins.
     */
    private String getPlayerWithMostWins() {
        List<PlayerStatistics> leaderboard = scoreRepository.getLeaderboard();
        if (leaderboard.isEmpty()) {
            return "N/A";
        }
        return leaderboard.get(0).getUsername();
    }

    /**
     * Gets total questions played (sum of all games).
     */
    private int getTotalQuestionsPlayed() {
        List<PlayerStatistics> stats = scoreRepository.getLeaderboard();
        int total = 0;
        for (PlayerStatistics stat : stats) {
            total += stat.getTotalGames() * 10; // Assuming 10 questions per game
        }
        return total;
    }

    /**
     * Gets highest score ever recorded.
     */
    private int getHighestScoreEverRecorded() {
        List<PlayerStatistics> leaderboard = scoreRepository.getLeaderboard();
        if (leaderboard.isEmpty()) {
            return 0;
        }
        return leaderboard.get(0).getTotalScore();
    }
}
```

### Step 4: Update ClientHandler to Support Admin Commands

**File**: `src/main/java/org/game/server/ClientHandler.java`

Add to imports:
```java
import org.game.admin.service.AdminService;
```

Add field:
```java
private AdminService adminService;
```

Update constructor:
```java
public ClientHandler(Socket socket, AuthService authService, GameManager gameManager, 
                    ScoreRepository scoreRepository, AdminService adminService) throws IOException {
    // ... existing code
    this.adminService = adminService;
}
```

Add admin command handler:
```java
/**
 * Handles ADMIN_STATS command (admin only)
 */
private void handleAdminStats() {
    if (sessionId == null) {
        sendResponse("401|Not authenticated");
        return;
    }
    
    // Check if user is admin
    if (!authService.isAdmin(username)) {
        sendResponse("403|Forbidden - Admin access required");
        return;
    }
    
    AdminStatistics stats = adminService.getStatistics();
    
    String response = "200|Admin Statistics|" +
            "Total Players:" + stats.getTotalPlayersConnected() + "|" +
            "Player with Most Wins:" + stats.getPlayerWithMostWins() + "|" +
            "Total Questions Played:" + stats.getTotalQuestionsPlayed() + "|" +
            "Highest Score:" + stats.getHighestScoreEverRecorded();
    
    sendResponse(response);
}
```

Add to handleMessage switch:
```java
case "ADMIN_STATS":
    handleAdminStats();
    break;
```

### Step 5: Update AuthService to Check Admin Role

**File**: `src/main/java/org/game/auth/service/AuthService.java`

Add method:
```java
/**
 * Checks if user is admin.
 */
public boolean isAdmin(String username) {
    User user = userRepository.getUserByUsername(username);
    return user != null && user.isAdmin();
}
```

### Step 6: Update GameServer to Initialize AdminService

**File**: `src/main/java/org/game/server/GameServer.java`

Add field:
```java
private AdminService adminService;
```

Update initializeServices:
```java
private void initializeServices() {
    // ... existing code
    
    // Initialize admin service
    adminService = new AdminService(userRepository, scoreRepository);
    
    // ... rest of code
}
```

Update ClientHandler creation:
```java
ClientHandler clientHandler = new ClientHandler(socket, authService, gameManager, 
                                               scoreRepository, adminService);
```

### Step 7: Create Sample Admin User

**File**: `data/users.json`

Add admin user:
```json
{
  "users": [
    {
      "id": "admin-001",
      "name": "Administrator",
      "username": "admin",
      "passwordHash": "$2a$10$...", // Bcrypt hash of "admin123"
      "role": "ADMIN",
      "createdAt": 1234567890
    },
    // ... other users
  ]
}
```

---

## Testing the Admin Panel

### Test 1: Admin Login
```
REGISTER Admin admin admin123
LOGIN admin admin123
```

### Test 2: View Admin Statistics
```
ADMIN_STATS
```

Expected response:
```
200|Admin Statistics|Total Players:5|Player with Most Wins:alice|Total Questions Played:50|Highest Score:850
```

### Test 3: Non-Admin Access Denied
```
LOGIN player1 password
ADMIN_STATS
```

Expected response:
```
403|Forbidden - Admin access required
```

---

## Files to Create/Modify

### Create (2 files)
1. `src/main/java/org/game/admin/model/AdminStatistics.java`
2. `src/main/java/org/game/admin/service/AdminService.java`

### Modify (4 files)
1. `src/main/java/org/game/user/model/User.java` - Add role field
2. `src/main/java/org/game/auth/service/AuthService.java` - Add isAdmin method
3. `src/main/java/org/game/server/ClientHandler.java` - Add admin command handler
4. `src/main/java/org/game/server/GameServer.java` - Initialize AdminService

### Update (1 file)
1. `data/users.json` - Add admin user

---

## Implementation Checklist

- [ ] Create AdminStatistics model
- [ ] Create AdminService
- [ ] Add role field to User model
- [ ] Add isAdmin method to AuthService
- [ ] Add admin command handler to ClientHandler
- [ ] Update GameServer to initialize AdminService
- [ ] Create admin user in users.json
- [ ] Test admin login
- [ ] Test admin statistics command
- [ ] Test non-admin access denial

---

## Estimated Time Breakdown

- Model creation: 15 minutes
- Service creation: 30 minutes
- ClientHandler updates: 20 minutes
- GameServer updates: 15 minutes
- Testing: 30 minutes
- **Total**: 1.5-2 hours

---

## Alternative Implementation

If you want a simpler implementation without creating separate classes:

1. Add admin check directly in ClientHandler
2. Calculate statistics on-the-fly
3. No separate AdminService needed

This would reduce implementation time to 30-45 minutes.

---

## Notes

- Admin role can be set during user creation or registration
- Statistics are calculated from existing repositories
- No new data structures needed
- Backward compatible with existing code

---

## Next Steps

1. Follow the implementation steps above
2. Test each step
3. Verify admin commands work
4. Update documentation

---

**Status**: Ready for implementation
**Difficulty**: Medium
**Time**: 1.5-2 hours
