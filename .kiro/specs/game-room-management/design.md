# Design Document: Game Room Management

## Overview

The Game Room Management system orchestrates the complete lifecycle of trivia game rooms. It manages player joining, team balancing, question distribution, answer collection, scoring, and game completion. The system maintains game state, enforces game rules, and coordinates with the Question Repository and Score Repository.

## Architecture

```
┌─────────────────────────────────────────────────────────┐
│           Game Room Management Layer                     │
├─────────────────────────────────────────────────────────┤
│                                                           │
│  ┌──────────────────┐         ┌──────────────────┐      │
│  │  Game_Manager    │         │  Room_Repository │      │
│  │  (Game Logic)    │◄────────┤  (Room State)    │      │
│  └──────────────────┘         └──────────────────┘      │
│         │                              │                 │
│         ├─────────────────────────────┤                 │
│         ▼                              ▼                 │
│  ┌──────────────────┐         ┌──────────────────┐      │
│  │ Question_Client  │         │ Score_Repository │      │
│  │ (Questions)      │         │ (Results)        │      │
│  └──────────────────┘         └──────────────────┘      │
│                                                           │
│  ┌──────────────────┐         ┌──────────────────┐      │
│  │  Game_Room       │         │  Team            │      │
│  │  (Room State)    │         │  (Team Data)     │      │
│  └──────────────────┘         └──────────────────┘      │
│                                                           │
└─────────────────────────────────────────────────────────┘
```

## Components and Interfaces

### Component 1: Game Room

**Responsibility**: Represent a single game room with its state and players

**Class**: `GameRoom`

**Fields**:
- `roomId: String` - Unique identifier (UUID)
- `ownerId: String` - Username of room owner
- `state: String` - One of "Waiting", "Playing", "Finished"
- `roomType: String` - "PUBLIC" or "PRIVATE"
- `players: List<Player>` - All players in room
- `teamA: List<Player>` - Team A players
- `teamB: List<Player>` - Team B players
- `currentQuestion: Question` - Current question being answered
- `currentRound: int` - Round number
- `totalRounds: int` - Total rounds in game
- `roundTimer: long` - Milliseconds remaining in current round
- `playerAnswers: Map<String, String>` - Username → Answer (A, B, C, D)
- `createdAt: long` - Timestamp of room creation
- `lastActivity: long` - Timestamp of last activity

**Methods**:
- `GameRoom(roomId, ownerId, roomType)` - Constructor
- `addPlayer(player): void` - Add player to room
- `removePlayer(username): void` - Remove player from room
- `getPlayers(): List<Player>` - Get all players
- `getTeamA(): List<Player>` - Get Team A
- `getTeamB(): List<Player>` - Get Team B
- `getPlayerCount(): int` - Get total player count
- `getTeamACount(): int` - Get Team A size
- `getTeamBCount(): int` - Get Team B size
- `setCurrentQuestion(question): void` - Set current question
- `recordAnswer(username, answer): void` - Record player answer
- `getAnswer(username): String` - Get player's answer
- `getAllAnswers(): Map<String, String>` - Get all answers
- `clearAnswers(): void` - Clear all answers for new round
- `setState(state): void` - Change room state
- `getState(): String` - Get current state
- `isActive(): boolean` - Check if room is active

### Component 2: Player

**Responsibility**: Represent a player in a game room

**Class**: `Player`

**Fields**:
- `username: String` - Player's username
- `team: String` - "A" or "B"
- `score: int` - Player's current score
- `roundScore: int` - Score in current round
- `answeredCount: int` - Number of questions answered

**Methods**:
- `Player(username)` - Constructor
- `setTeam(team): void` - Assign to team
- `getTeam(): String` - Get team
- `addScore(points): void` - Add points to score
- `addRoundScore(points): void` - Add points to round score
- `resetRoundScore(): void` - Reset round score for new round
- `getScore(): int` - Get total score
- `getRoundScore(): int` - Get round score
- `incrementAnsweredCount(): void` - Increment answered count

### Component 3: Team

**Responsibility**: Represent a team in a game room

**Class**: `Team`

**Fields**:
- `teamId: String` - "A" or "B"
- `players: List<Player>` - Team members
- `score: int` - Team's total score
- `roundScore: int` - Team's score in current round

**Methods**:
- `Team(teamId)` - Constructor
- `addPlayer(player): void` - Add player to team
- `removePlayer(username): void` - Remove player from team
- `getPlayers(): List<Player>` - Get all players
- `getPlayerCount(): int` - Get team size
- `addScore(points): void` - Add points to team score
- `addRoundScore(points): void` - Add points to round score
- `resetRoundScore(): void` - Reset round score
- `getScore(): int` - Get total score
- `getRoundScore(): int` - Get round score

### Component 4: Game Manager

**Responsibility**: Orchestrate game logic and room lifecycle

**Class**: `GameManager`

**Fields**:
- `rooms: Map<String, GameRoom>` - Active rooms (roomId → GameRoom)
- `questionClient: QuestionClient` - Client for fetching questions
- `scoreRepository: ScoreRepository` - For persisting results
- `maxPlayersPerTeam: int` - Maximum team size (e.g., 5)
- `roundDuration: long` - Milliseconds per round (e.g., 30000)
- `totalRounds: int` - Number of rounds per game (e.g., 10)

**Methods**:
- `GameManager(questionClient, scoreRepository)` - Constructor
- `createRoom(ownerId, roomType): String` - Create room, return roomId
- `joinRoom(roomId, username): JoinResponse` - Join room, return team assignment
- `startGame(roomId): void` - Start game in room
- `submitAnswer(roomId, username, answer): void` - Record player answer
- `nextRound(roomId): void` - Move to next round
- `endGame(roomId): void` - End game and calculate results
- `playerDisconnected(roomId, username): void` - Handle disconnection
- `getRoomState(roomId): String` - Get room state
- `getRoom(roomId): GameRoom` - Get room object
- `deleteRoom(roomId): void` - Delete room
- `cleanupInactiveRooms(): void` - Remove inactive rooms
- `evaluateAnswers(roomId): Map<String, Integer>` - Score answers, return points per player

**Return Types**:
```
JoinResponse {
  success: boolean
  roomId: String
  team: String ("A" or "B")
  message: String
}
```

### Component 5: Room Repository

**Responsibility**: Persist and retrieve game room data

**Class**: `RoomRepository`

**Fields**:
- `rooms: Map<String, GameRoom>` - In-memory room storage

**Methods**:
- `saveRoom(room): void` - Save room state
- `getRoom(roomId): GameRoom` - Retrieve room
- `deleteRoom(roomId): void` - Delete room
- `getAllRooms(): List<GameRoom>` - Get all rooms
- `getRoomsByState(state): List<GameRoom>` - Get rooms by state

## Data Models

### Game Room Entity

```
GameRoom {
  roomId: String (PK, UUID)
  ownerId: String (FK to User)
  state: String (enum: "Waiting" | "Playing" | "Finished")
  roomType: String (enum: "PUBLIC" | "PRIVATE")
  players: List<Player>
  teamA: List<Player>
  teamB: List<Player>
  currentQuestion: Question
  currentRound: int
  totalRounds: int
  roundTimer: long (milliseconds)
  playerAnswers: Map<String, String>
  createdAt: long (timestamp)
  lastActivity: long (timestamp)
}
```

### Player Entity

```
Player {
  username: String (FK to User)
  team: String (enum: "A" | "B")
  score: int
  roundScore: int
  answeredCount: int
}
```

## Correctness Properties

A property is a characteristic or behavior that should hold true across all valid executions of a system—essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.

### Property 1: Room Creation Generates Unique ID

**For any** room creation request, the returned roomId should be unique and not match any existing room.

**Validates: Requirements 1.1, 1.5**

### Property 2: Creator Becomes First Player

**For any** room creation by user U, the room should contain U as the first player and room owner.

**Validates: Requirements 1.3, 1.4**

### Property 3: Player Join Adds to Room

**For any** player P joining room R, the room's player list should contain P after the join.

**Validates: Requirements 2.1**

### Property 4: Team Assignment Balances Teams

**For any** sequence of player joins, teams should remain balanced (difference ≤ 1 player).

**Validates: Requirements 3.1, 3.2**

### Property 5: Team Size Respects Maximum

**For any** team, the team size should never exceed the maximum (e.g., 5 players).

**Validates: Requirements 3.4, 3.5, 3.6**

### Property 6: Game Start Requires Minimum Players

**For any** room with fewer than 2 players, starting the game should fail.

**Validates: Requirements 4.1**

### Property 7: Game Start Changes State

**For any** successful game start, the room state should change from "Waiting" to "Playing".

**Validates: Requirements 4.2**

### Property 8: Question Distribution to All Players

**For any** round start, all players in the room should receive the same question.

**Validates: Requirements 5.1, 5.2**

### Property 9: Answer Validation

**For any** answer submission, only valid answers (A, B, C, D) should be recorded.

**Validates: Requirements 6.2, 6.3**

### Property 10: Last Answer Wins

**For any** player submitting multiple answers to the same question, only the last answer should be recorded.

**Validates: Requirements 6.5**

### Property 11: Correct Answer Awards Points

**For any** correct answer, the player should receive points and the team should receive points.

**Validates: Requirements 7.2, 7.3**

### Property 12: Incorrect Answer Awards Zero

**For any** incorrect answer, the player should receive 0 points.

**Validates: Requirements 7.4**

### Property 13: Game End Calculates Scores

**For any** game end, final scores should be calculated and persisted correctly.

**Validates: Requirements 8.2, 8.3, 8.5**

### Property 14: Player Removal Rebalances Teams

**For any** player removal, teams should remain balanced (difference ≤ 1).

**Validates: Requirements 3.3, 9.2**

### Property 15: Disconnection Removes Player

**For any** player disconnection, the player should be removed from the room.

**Validates: Requirements 9.1**

### Property 16: Empty Room Cleanup

**For any** room that becomes empty, the room should be deleted.

**Validates: Requirements 9.6, 10.3**

## Error Handling

**Room Creation Errors**:
- System error → return null

**Join Errors**:
- Room not found → return error
- Room already playing → return error
- Player already in room → return error
- Both teams full → return error

**Game Start Errors**:
- Fewer than 2 players → return error
- Room already playing → return error
- Not room owner → return error

**Answer Submission Errors**:
- Invalid answer (not A, B, C, D) → return error
- Round timer expired → return error
- Player not in room → return error

**Game End Errors**:
- Room not found → return error
- Game not finished → return error

## Testing Strategy

### Unit Tests

Unit tests verify specific examples and edge cases:

1. **Room Creation**
   - Room created with unique ID
   - Creator is first player
   - Room state is "Waiting"

2. **Player Joining**
   - Player added to room
   - Teams balanced correctly
   - Maximum team size enforced
   - Duplicate join rejected

3. **Team Balancing**
   - Teams remain balanced
   - New player joins smaller team
   - Equal teams assign to Team A

4. **Game Start**
   - Requires minimum 2 players
   - Changes state to "Playing"
   - Fetches first question

5. **Answer Collection**
   - Valid answers recorded
   - Invalid answers rejected
   - Last answer wins
   - Timer expiration stops answers

6. **Scoring**
   - Correct answers award points
   - Incorrect answers award 0
   - Team scores calculated
   - Final scores persisted

7. **Player Disconnection**
   - Player removed from room
   - Teams rebalanced
   - Empty room deleted

### Property-Based Tests

Property-based tests verify universal properties across many generated inputs.

**Configuration**:
- Minimum 100 iterations per property test
- Generate random player joins/leaves
- Generate random answer submissions
- Each test tagged with property number and requirements reference

**Test Tags Format**:
```
Feature: game-room-management, Property 1: Room Creation Generates Unique ID
Feature: game-room-management, Property 2: Creator Becomes First Player
Feature: game-room-management, Property 3: Player Join Adds to Room
Feature: game-room-management, Property 4: Team Assignment Balances Teams
Feature: game-room-management, Property 5: Team Size Respects Maximum
Feature: game-room-management, Property 6: Game Start Requires Minimum Players
Feature: game-room-management, Property 7: Game Start Changes State
Feature: game-room-management, Property 8: Question Distribution to All Players
Feature: game-room-management, Property 9: Answer Validation
Feature: game-room-management, Property 10: Last Answer Wins
Feature: game-room-management, Property 11: Correct Answer Awards Points
Feature: game-room-management, Property 12: Incorrect Answer Awards Zero
Feature: game-room-management, Property 13: Game End Calculates Scores
Feature: game-room-management, Property 14: Player Removal Rebalances Teams
Feature: game-room-management, Property 15: Disconnection Removes Player
Feature: game-room-management, Property 16: Empty Room Cleanup
```

**Property Test Library**: Use jqwik or similar Java property-based testing framework

