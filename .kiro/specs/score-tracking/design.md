# Design Document: Score Tracking & History

## Overview

The Score Tracking system records and manages game results with comprehensive persistence and retrieval capabilities. It maintains score records, generates leaderboards, calculates player statistics, and provides admin monitoring. The system uses JSON file storage with in-memory indexing for performance and supports immutable score records.

## Architecture

```
┌─────────────────────────────────────────────────────────┐
│              Score Tracking Layer                        │
├─────────────────────────────────────────────────────────┤
│                                                           │
│  ┌──────────────────┐         ┌──────────────────┐      │
│  │ Score_Record     │         │ Score_Repository │      │
│  │ (Immutable)      │◄────────┤ (Persistence)    │      │
│  └──────────────────┘         └──────────────────┘      │
│                                        │                 │
│         ┌──────────────────────────────┼──────────────┐  │
│         ▼                              ▼              ▼  │
│  ┌──────────────────┐         ┌──────────────────┐      │
│  │ Leaderboard      │         │ Statistics       │      │
│  │ (Cached)         │         │ (Aggregated)     │      │
│  └──────────────────┘         └──────────────────┘      │
│                                        │                 │
│                                        ▼                 │
│                            ┌──────────────────┐          │
│                            │  JSON_Serializer │          │
│                            │  (Gson)          │          │
│                            └──────────────────┘          │
│                                        │                 │
│                                        ▼                 │
│                            ┌──────────────────┐          │
│                            │  scores.json     │          │
│                            │  (File Storage)  │          │
│                            └──────────────────┘          │
│                                                           │
└─────────────────────────────────────────────────────────┘
```

## Components and Interfaces

### Component 1: Score Record

**Responsibility**: Represent an immutable score record

**Class**: `ScoreRecord`

**Fields**:
- `recordId: String` - Unique identifier (UUID)
- `username: String` - Player's username (FK to User)
- `score: int` - Points earned in game (0-1000)
- `team: String` - Team assignment ("A" or "B")
- `gameType: String` - Type of game (e.g., "Trivia", "Team Trivia")
- `timestamp: long` - When game ended (milliseconds since epoch)
- `roomId: String` - Room where game was played
- `createdAt: long` - When record was created

**Methods**:
- `ScoreRecord(username, score, team, gameType, timestamp, roomId)` - Constructor
- `isValid(): boolean` - Validate all fields
- `getValidationErrors(): List<String>` - Return validation errors
- `getRecordId(): String`
- `getUsername(): String`
- `getScore(): int`
- `getTeam(): String`
- `getGameType(): String`
- `getTimestamp(): long`
- `getRoomId(): String`
- `getCreatedAt(): long`

**Immutability**: All fields are final, no setters

### Component 2: Player Statistics

**Responsibility**: Represent aggregated player statistics

**Class**: `PlayerStatistics`

**Fields**:
- `username: String` - Player's username
- `totalGames: int` - Total games played
- `totalScore: int` - Sum of all scores
- `averageScore: double` - Average score per game
- `totalWins: int` - Number of games won
- `winRate: double` - Percentage of games won
- `lastGameTimestamp: long` - When last game was played

**Methods**:
- `PlayerStatistics(username)` - Constructor
- `addGameResult(score, won): void` - Update statistics with new game
- `getUsername(): String`
- `getTotalGames(): int`
- `getTotalScore(): int`
- `getAverageScore(): double`
- `getTotalWins(): int`
- `getWinRate(): double`
- `getLastGameTimestamp(): long`

### Component 3: Score Repository

**Responsibility**: Manage persistence and retrieval of score records

**Class**: `ScoreRepository`

**Fields**:
- `records: List<ScoreRecord>` - All score records
- `recordsByUsername: Map<String, List<ScoreRecord>>` - Index by username
- `recordsByTeam: Map<String, List<ScoreRecord>>` - Index by team
- `recordsByTimestamp: TreeMap<Long, ScoreRecord>` - Index by timestamp
- `playerStats: Map<String, PlayerStatistics>` - Cached statistics
- `leaderboard: List<PlayerStatistics>` - Cached leaderboard
- `leaderboardLastUpdated: long` - Timestamp of last leaderboard update
- `filePath: String` - Path to scores.json
- `gson: Gson` - JSON serializer/deserializer

**Methods**:
- `ScoreRepository(filePath)` - Constructor, loads records from file
- `addScoreRecord(record): void` - Add new score record
- `getScoreHistory(username): List<ScoreRecord>` - Get player's history
- `getPlayerStatistics(username): PlayerStatistics` - Get player stats
- `getLeaderboard(): List<PlayerStatistics>` - Get top players
- `getLeaderboard(timePeriod, limit): List<PlayerStatistics>` - Get filtered leaderboard
- `getGlobalStatistics(): GlobalStatistics` - Get system-wide stats
- `getPlayerActivity(username): PlayerActivity` - Get player activity
- `getAllPlayers(): List<String>` - Get all player usernames
- `saveToFile(): void` - Persist all records to scores.json
- `loadFromFile(): void` - Load records from scores.json
- `updateLeaderboardCache(): void` - Refresh cached leaderboard
- `deleteScoreRecord(recordId, adminUsername): void` - Delete record (admin only)

**Return Types**:
```
GlobalStatistics {
  totalGames: int
  totalPlayers: int
  averageScore: double
  mostActivePlayers: List<String>
}

PlayerActivity {
  username: String
  lastGameTimestamp: long
  gamesLast24Hours: int
  gamesLast7Days: int
}
```

### Component 4: Leaderboard Manager

**Responsibility**: Generate and cache leaderboards

**Class**: `LeaderboardManager`

**Fields**:
- `scoreRepository: ScoreRepository` - Reference to score data
- `leaderboard: List<PlayerStatistics>` - Cached leaderboard
- `leaderboardLastUpdated: long` - Last update timestamp
- `cacheExpiration: long` - Cache validity duration (5 minutes)

**Methods**:
- `LeaderboardManager(scoreRepository)` - Constructor
- `getLeaderboard(): List<PlayerStatistics>` - Get cached leaderboard
- `getLeaderboard(timePeriod, limit): List<PlayerStatistics>` - Get filtered leaderboard
- `updateLeaderboard(): void` - Refresh cache
- `isCacheValid(): boolean` - Check if cache is still valid

## Data Models

### Score Record Entity

```
ScoreRecord {
  recordId: String (PK, UUID)
  username: String (FK to User)
  score: int (0-1000)
  team: String (enum: "A" | "B")
  gameType: String
  timestamp: long (milliseconds since epoch)
  roomId: String
  createdAt: long (milliseconds since epoch)
}
```

### Storage Format (scores.json)

```json
{
  "records": [
    {
      "recordId": "r123",
      "username": "john_doe",
      "score": 85,
      "team": "A",
      "gameType": "Trivia",
      "timestamp": 1700000000000,
      "roomId": "room123",
      "createdAt": 1700000000000
    }
  ]
}
```

## Correctness Properties

A property is a characteristic or behavior that should hold true across all valid executions of a system—essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.

### Property 1: Score Record Creation Persists

**For any** valid score record, after creation, retrieving the player's history should include that record.

**Validates: Requirements 1.1, 1.2, 1.3, 1.4, 1.6, 2.1, 2.5**

### Property 2: Score Record Immutability

**For any** score record created, attempting to modify it should fail or return the original unchanged.

**Validates: Requirements 7.1, 7.2, 7.3**

### Property 3: Score History Sorted by Timestamp

**For any** player's score history, records should be sorted by timestamp in descending order (newest first).

**Validates: Requirements 3.2**

### Property 4: Leaderboard Ranking Correct

**For any** leaderboard, players should be ranked by total score in descending order (highest first).

**Validates: Requirements 4.1, 4.2**

### Property 5: Leaderboard Excludes Zero-Game Players

**For any** leaderboard, players with no games should not appear.

**Validates: Requirements 4.5**

### Property 6: Statistics Calculation Accurate

**For any** player with N games, total score should equal sum of all game scores, and average should equal total/N.

**Validates: Requirements 3.5, 4.2**

### Property 7: Score Validation Enforcement

**For any** invalid score record (invalid username, negative score, invalid team, etc.), creation should fail with validation error.

**Validates: Requirements 6.1, 6.2, 6.3, 6.4, 6.5, 6.6**

### Property 8: Score Persistence Round Trip

**For any** set of score records persisted to scores.json, loading from the file should produce an equivalent set with all fields intact.

**Validates: Requirements 2.1, 2.2, 2.5**

### Property 9: File Corruption Resilience

**When** scores.json is missing, corrupted, or unreadable, the system should initialize with an empty record list and continue operating.

**Validates: Requirements 2.3**

### Property 10: Data Integrity with Multiple Records

**For any** sequence of score record additions, the final persisted state should contain exactly those records with no data loss or duplication.

**Validates: Requirements 2.4**

### Property 11: Concurrent Score Recording

**For any** concurrent score record additions, each should be recorded independently without race conditions or data corruption.

**Validates: Requirements 1.5**

### Property 12: Admin Access Control

**For any** admin statistics request, the data should be returned only if requester has Admin role.

**Validates: Requirements 5.4**

## Error Handling

**Score Record Validation Errors**:
- Invalid username → "Username must be non-empty and exist in system"
- Invalid score → "Score must be between 0 and 1000"
- Invalid team → "Team must be 'A' or 'B'"
- Invalid gameType → "Game type must be non-empty"
- Invalid timestamp → "Timestamp must be valid and not in future"

**Retrieval Errors**:
- Player not found → return empty list
- No records found → return empty list

**File Errors**:
- Missing scores.json → Initialize empty list, create file on first save
- Corrupted JSON → Log error, initialize empty list
- Permission denied → Log error, attempt to continue with in-memory cache

**Admin Errors**:
- Insufficient permissions → "Insufficient permissions for this operation"
- Record not found → "Score record not found"

## Testing Strategy

### Unit Tests

Unit tests verify specific examples and edge cases:

1. **Score Record Creation**
   - Valid record creation succeeds
   - Invalid username rejected
   - Invalid score rejected
   - Invalid team rejected
   - Invalid gameType rejected
   - Invalid timestamp rejected

2. **Score Repository**
   - Add score record succeeds
   - Retrieve player history works
   - Calculate statistics correctly
   - Generate leaderboard correctly
   - File persistence works
   - Missing file handled gracefully
   - Corrupted JSON handled gracefully

3. **Player Statistics**
   - Statistics calculated correctly
   - Average score accurate
   - Win rate accurate
   - Last game timestamp updated

4. **Leaderboard**
   - Leaderboard sorted by score
   - Leaderboard excludes zero-game players
   - Leaderboard caching works
   - Time period filtering works
   - Limit parameter works

5. **Admin Monitoring**
   - Global statistics calculated
   - Player activity retrieved
   - Admin access control enforced

### Property-Based Tests

Property-based tests verify universal properties across many generated inputs.

**Configuration**:
- Minimum 100 iterations per property test
- Generate random valid score records
- Generate edge cases: boundary scores, various timestamps
- Each test tagged with property number and requirements reference

**Test Tags Format**:
```
Feature: score-tracking, Property 1: Score Record Creation Persists
Feature: score-tracking, Property 2: Score Record Immutability
Feature: score-tracking, Property 3: Score History Sorted by Timestamp
Feature: score-tracking, Property 4: Leaderboard Ranking Correct
Feature: score-tracking, Property 5: Leaderboard Excludes Zero-Game Players
Feature: score-tracking, Property 6: Statistics Calculation Accurate
Feature: score-tracking, Property 7: Score Validation Enforcement
Feature: score-tracking, Property 8: Score Persistence Round Trip
Feature: score-tracking, Property 9: File Corruption Resilience
Feature: score-tracking, Property 10: Data Integrity with Multiple Records
Feature: score-tracking, Property 11: Concurrent Score Recording
Feature: score-tracking, Property 12: Admin Access Control
```

**Property Test Library**: Use jqwik or similar Java property-based testing framework

