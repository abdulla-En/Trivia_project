# Implementation Plan: Game Room Management

## Overview

This implementation plan breaks down the Game Room Management system into discrete coding tasks. The approach builds on previous systems: first implement data models (GameRoom, Player, Team), then the Game Manager with core logic, then integrate with Question and Score repositories. Each task builds on previous work with no orphaned code.

## Tasks

- [ ] 1. Set up game room management project structure
  - Create package structure: `org.game.room.model`, `org.game.room.manager`, `org.game.room.repository`
  - Create custom exception classes: `RoomException`, `GameException`, `InvalidAnswerException`
  - _Requirements: 1.1, 2.1_

- [ ] 2. Implement Game Room data models
  - [ ] 2.1 Create Player class
    - Implement fields: username, team, score, roundScore, answeredCount
    - Implement constructor: `Player(username)`
    - Implement team assignment: `setTeam(team): void`
    - Implement scoring methods: `addScore(points)`, `addRoundScore(points)`, `resetRoundScore()`
    - Implement getters for all fields
    - _Requirements: 2.1, 3.1, 7.2, 7.3, 7.4_

  - [ ] 2.2 Create Team class
    - Implement fields: teamId, players, score, roundScore
    - Implement constructor: `Team(teamId)`
    - Implement player management: `addPlayer(player)`, `removePlayer(username)`
    - Implement scoring methods: `addScore(points)`, `addRoundScore(points)`, `resetRoundScore()`
    - Implement getters for all fields
    - _Requirements: 3.1, 3.2, 7.2, 7.3, 7.5_

  - [ ] 2.3 Create GameRoom class
    - Implement fields: roomId, ownerId, state, roomType, players, teamA, teamB, currentQuestion, currentRound, totalRounds, roundTimer, playerAnswers, createdAt, lastActivity
    - Implement constructor: `GameRoom(roomId, ownerId, roomType)`
    - Implement player management: `addPlayer(player)`, `removePlayer(username)`
    - Implement question management: `setCurrentQuestion(question)`, `getCurrentQuestion()`
    - Implement answer management: `recordAnswer(username, answer)`, `getAnswer(username)`, `getAllAnswers()`, `clearAnswers()`
    - Implement state management: `setState(state)`, `getState()`, `isActive()`
    - Implement getters for all fields
    - _Requirements: 1.1, 1.2, 1.3, 1.4, 1.6, 2.1, 4.2, 5.1, 6.1, 8.1_

  - [ ]* 2.4 Write unit tests for data models
    - Test Player creation and scoring
    - Test Team creation and player management
    - Test GameRoom creation and state management
    - _Requirements: 1.1, 2.1, 3.1, 7.2, 7.3_

- [ ] 3. Implement Room Repository
  - [ ] 3.1 Create RoomRepository class
    - Implement fields: `rooms: Map<String, GameRoom>` (use ConcurrentHashMap for thread-safety)
    - Implement `saveRoom(room): void` method
    - Implement `getRoom(roomId): GameRoom` method
    - Implement `deleteRoom(roomId): void` method
    - Implement `getAllRooms(): List<GameRoom>` method
    - Implement `getRoomsByState(state): List<GameRoom>` method
    - _Requirements: 1.1, 1.2, 1.3, 1.4, 1.5, 1.6_

  - [ ]* 3.2 Write unit tests for RoomRepository
    - Test save and retrieve room
    - Test delete room
    - Test get all rooms
    - Test get rooms by state
    - _Requirements: 1.1, 1.2_

- [ ] 4. Implement Game Manager - Core Methods
  - [ ] 4.1 Create GameManager class
    - Implement fields: rooms, questionClient, scoreRepository, maxPlayersPerTeam, roundDuration, totalRounds
    - Implement constructor: `GameManager(questionClient, scoreRepository)`
    - _Requirements: 1.1, 2.1, 4.1, 5.1_

  - [ ] 4.2 Implement room creation in GameManager
    - Implement `createRoom(ownerId, roomType): String` method
    - Generate unique roomId (UUID)
    - Create GameRoom with owner as first player
    - Set room state to "Waiting"
    - Store in RoomRepository
    - Return roomId
    - _Requirements: 1.1, 1.2, 1.3, 1.4, 1.5, 1.6_

  - [ ] 4.3 Implement player joining in GameManager
    - Implement `joinRoom(roomId, username): JoinResponse` method
    - Validate room exists and is in "Waiting" state
    - Check player not already in room
    - Create Player object
    - Assign to team using balancing logic
    - Add to room
    - Return JoinResponse with team assignment
    - _Requirements: 2.1, 2.2, 2.3, 2.4, 2.5, 2.6, 2.7_

  - [ ] 4.4 Implement team balancing in GameManager
    - Implement team balancing logic in joinRoom
    - Assign to team with fewer players
    - If equal, assign to Team A
    - Check maximum team size
    - Reject if both teams full
    - _Requirements: 3.1, 3.2, 3.4, 3.5, 3.6_

  - [ ]* 4.5 Write property test for room creation and joining
    - **Property 1: Room Creation Generates Unique ID**
    - **Property 2: Creator Becomes First Player**
    - **Property 3: Player Join Adds to Room**
    - **Property 4: Team Assignment Balances Teams**
    - **Property 5: Team Size Respects Maximum**
    - **Validates: Requirements 1.1, 1.2, 1.3, 1.4, 1.5, 1.6, 2.1, 2.2, 2.3, 3.1, 3.2, 3.4, 3.5, 3.6**

  - [ ]* 4.6 Write unit tests for GameManager core methods
    - Test room creation
    - Test player joining
    - Test team balancing
    - Test maximum team size
    - _Requirements: 1.1, 1.2, 1.3, 1.4, 1.5, 1.6, 2.1, 2.2, 2.3, 3.1, 3.2, 3.4, 3.5, 3.6_

- [ ] 5. Implement Game Manager - Game Flow
  - [ ] 5.1 Implement game start in GameManager
    - Implement `startGame(roomId): void` method
    - Validate at least 2 players in room
    - Change room state to "Playing"
    - Fetch first question from QuestionClient
    - Set current question in room
    - Initialize round timer
    - Notify all players
    - _Requirements: 4.1, 4.2, 4.3, 4.4, 4.5, 4.6_

  - [ ] 5.2 Implement answer submission in GameManager
    - Implement `submitAnswer(roomId, username, answer): void` method
    - Validate answer is A, B, C, or D
    - Check timer not expired
    - Record answer (last answer wins)
    - Check if all players answered or timer expired
    - If so, call evaluateAnswers and nextRound
    - _Requirements: 6.1, 6.2, 6.3, 6.4, 6.5, 6.6_

  - [ ] 5.3 Implement answer evaluation in GameManager
    - Implement `evaluateAnswers(roomId): Map<String, Integer>` method
    - Compare each answer to correct answer
    - Award points for correct answers (e.g., 10 points)
    - Award 0 for incorrect or missing answers
    - Update player and team scores
    - Return points per player
    - _Requirements: 7.1, 7.2, 7.3, 7.4, 7.5, 7.6_

  - [ ] 5.4 Implement round progression in GameManager
    - Implement `nextRound(roomId): void` method
    - Clear all answers
    - Increment round counter
    - Check if game should end (all rounds complete)
    - If not, fetch next question and continue
    - If yes, call endGame
    - _Requirements: 5.5, 5.6, 8.1_

  - [ ] 5.5 Implement game end in GameManager
    - Implement `endGame(roomId): void` method
    - Change room state to "Finished"
    - Calculate final scores
    - Determine winning team
    - Persist results to ScoreRepository
    - Notify all players with results
    - _Requirements: 8.1, 8.2, 8.3, 8.4, 8.5, 8.6_

  - [ ]* 5.6 Write property test for game flow
    - **Property 6: Game Start Requires Minimum Players**
    - **Property 7: Game Start Changes State**
    - **Property 8: Question Distribution to All Players**
    - **Property 9: Answer Validation**
    - **Property 10: Last Answer Wins**
    - **Property 11: Correct Answer Awards Points**
    - **Property 12: Incorrect Answer Awards Zero**
    - **Property 13: Game End Calculates Scores**
    - **Validates: Requirements 4.1, 4.2, 4.3, 4.4, 4.5, 4.6, 5.1, 5.2, 5.3, 5.4, 5.5, 5.6, 6.1, 6.2, 6.3, 6.4, 6.5, 6.6, 7.1, 7.2, 7.3, 7.4, 7.5, 7.6, 8.1, 8.2, 8.3, 8.4, 8.5, 8.6**

  - [ ]* 5.7 Write unit tests for game flow
    - Test game start
    - Test answer submission
    - Test answer evaluation
    - Test round progression
    - Test game end
    - _Requirements: 4.1, 4.2, 4.3, 4.4, 4.5, 4.6, 5.1, 5.2, 5.3, 5.4, 5.5, 5.6, 6.1, 6.2, 6.3, 6.4, 6.5, 6.6, 7.1, 7.2, 7.3, 7.4, 7.5, 7.6, 8.1, 8.2, 8.3, 8.4, 8.5, 8.6_

- [ ] 6. Implement Game Manager - Disconnection and Cleanup
  - [ ] 6.1 Implement player disconnection handling
    - Implement `playerDisconnected(roomId, username): void` method
    - Remove player from room
    - Rebalance teams
    - If room owner disconnects, assign new owner
    - If all players disconnect, delete room
    - If game in progress, treat as no answer submitted
    - _Requirements: 9.1, 9.2, 9.3, 9.4, 9.5, 9.6_

  - [ ] 6.2 Implement room cleanup
    - Implement `cleanupInactiveRooms(): void` method
    - Find rooms in "Waiting" state inactive for 5+ minutes
    - Mark for cleanup and notify players
    - Delete rooms
    - Persist any results
    - _Requirements: 10.1, 10.2, 10.3, 10.4_

  - [ ] 6.3 Implement utility methods
    - Implement `getRoomState(roomId): String` method
    - Implement `getRoom(roomId): GameRoom` method
    - Implement `deleteRoom(roomId): void` method
    - _Requirements: 1.1, 2.1_

  - [ ]* 6.4 Write property test for disconnection and cleanup
    - **Property 14: Player Removal Rebalances Teams**
    - **Property 15: Disconnection Removes Player**
    - **Property 16: Empty Room Cleanup**
    - **Validates: Requirements 9.1, 9.2, 9.3, 9.4, 9.5, 9.6, 10.1, 10.2, 10.3, 10.4**

  - [ ]* 6.5 Write unit tests for disconnection and cleanup
    - Test player disconnection
    - Test team rebalancing after disconnect
    - Test owner reassignment
    - Test room deletion
    - Test inactive room cleanup
    - _Requirements: 9.1, 9.2, 9.3, 9.4, 9.5, 9.6, 10.1, 10.2, 10.3, 10.4_

- [ ] 7. Checkpoint - Ensure all tests pass
  - Run all unit tests for data models, repository, and manager
  - Run all property-based tests
  - Verify game flow works end-to-end
  - Verify team balancing works correctly
  - Ask the user if questions arise

- [ ] 8. Integrate Game Manager with ClientHandler
  - [ ] 8.1 Add GameManager instance to GameServer
    - Initialize GameManager in GameServer constructor
    - Pass QuestionClient and ScoreRepository references
    - _Requirements: 1.1, 2.1_

  - [ ] 8.2 Update ClientHandler to handle JOIN_PUBLIC_ROOM command
    - Parse JOIN_PUBLIC_ROOM command
    - Call GameManager.joinRoom()
    - Send response with roomId and team assignment
    - Store roomId in ClientHandler for future commands
    - _Requirements: 2.1, 2.2, 2.3, 2.4, 2.5, 2.6, 2.7_

  - [ ] 8.3 Update ClientHandler to handle ANSWER command
    - Parse ANSWER command: "ANSWER <choice>"
    - Verify user is authenticated and in a room
    - Call GameManager.submitAnswer()
    - Send confirmation or error response
    - _Requirements: 6.1, 6.2, 6.3, 6.4, 6.5, 6.6_

  - [ ] 8.4 Add game state notifications to ClientHandler
    - Send question to all players when round starts
    - Send scores after each round
    - Send final results when game ends
    - _Requirements: 5.1, 5.2, 5.3, 5.4, 8.1, 8.2, 8.3, 8.4, 8.5_

  - [ ] 8.5 Handle player disconnection in ClientHandler
    - Call GameManager.playerDisconnected() when client disconnects
    - Notify other players in room
    - _Requirements: 9.1, 9.2, 9.3, 9.4, 9.5, 9.6_

  - [ ]* 8.6 Write integration tests for ClientHandler game commands
    - Test JOIN_PUBLIC_ROOM flow
    - Test ANSWER command flow
    - Test game notifications
    - Test disconnection handling
    - _Requirements: 2.1, 2.2, 2.3, 2.4, 2.5, 2.6, 2.7, 6.1, 6.2, 6.3, 6.4, 6.5, 6.6, 8.1, 8.2, 8.3, 8.4, 8.5, 9.1, 9.2, 9.3, 9.4, 9.5, 9.6_

- [ ] 9. Final checkpoint - Ensure all tests pass
  - Run all unit tests
  - Run all property-based tests
  - Run integration tests
  - Verify complete game flow works end-to-end
  - Verify team balancing and scoring
  - Ask the user if questions arise

## Notes

- Tasks marked with `*` are optional and can be skipped for faster MVP
- Each task references specific requirements for traceability
- Checkpoints ensure incremental validation
- Property tests validate universal correctness properties
- Unit tests validate specific examples and edge cases
- All code should follow Java conventions and be well-documented
- Use ConcurrentHashMap for thread-safe room storage
- Maximum team size: 5 players per team
- Round duration: 30 seconds
- Total rounds per game: 10

