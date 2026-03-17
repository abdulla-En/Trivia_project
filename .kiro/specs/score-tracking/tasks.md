# Implementation Plan: Score Tracking & History

## Overview

This implementation plan breaks down the Score Tracking system into discrete coding tasks. The approach builds on previous systems: first implement the immutable ScoreRecord model, then the repository with persistence, then leaderboard and statistics generation, and finally integrate with Game Manager. Each task builds on previous work with no orphaned code.

## Tasks

- [ ] 1. Set up score tracking project structure
  - Create package structure: `org.game.score.model`, `org.game.score.repository`, `org.game.score.leaderboard`
  - Create custom exception classes: `ScoreValidationException`, `ScoreRepositoryException`
  - _Requirements: 1.1, 6.1_

- [ ] 2. Implement Score Record model
  - [ ] 2.1 Create immutable ScoreRecord class
    - Implement fields: recordId, username, score, team, gameType, timestamp, roomId, createdAt
    - Implement constructor with all fields
    - Make all fields final (immutable)
    - Implement getters for all fields
    - No setters (immutability)
    - _Requirements: 1.1, 1.2, 1.6, 7.1, 7.2, 7.3_

  - [ ] 2.2 Implement validation logic in ScoreRecord
    - Implement `isValid(): boolean` method
    - Implement `getValidationErrors(): List<String>` method
    - Validate username: non-empty and exists in system
    - Validate score: 0-1000 range
    - Validate team: "A" or "B" only
    - Validate gameType: non-empty
    - Validate timestamp: valid and not in future
    - _Requirements: 6.1, 6.2, 6.3, 6.4, 6.5, 6.6_

  - [ ]* 2.3 Write property test for ScoreRecord validation
    - **Property 7: Score Validation Enforcement**
    - **Validates: Requirements 6.1, 6.2, 6.3, 6.4, 6.5, 6.6**

  - [ ]* 2.4 Write unit tests for ScoreRecord
    - Test valid record creation
    - Test invalid username
    - Test invalid score
    - Test invalid team
    - Test invalid gameType
    - Test invalid timestamp
    - Test immutability
    - _Requirements: 1.1, 1.2, 6.1, 6.2, 6.3, 6.4, 6.5, 6.6, 7.1, 7.2, 7.3_

- [ ] 3. Implement Player Statistics model
  - [ ] 3.1 Create PlayerStatistics class
    - Implement fields: username, totalGames, totalScore, averageScore, totalWins, winRate, lastGameTimestamp
    - Implement constructor: `PlayerStatistics(username)`
    - Implement `addGameResult(score, won): void` method
    - Implement getters for all fields
    - Calculate averageScore and winRate dynamically
    - _Requirements: 3.5, 4.2, 6.1_

  - [ ]* 3.2 Write unit tests for PlayerStatistics
    - Test statistics calculation
    - Test average score accuracy
    - Test win rate accuracy
    - Test last game timestamp update
    - _Requirements: 3.5, 4.2_

- [ ] 4. Implement Score Repository with file persistence
  - [ ] 4.1 Create ScoreRepository class with in-memory storage
    - Implement fields: records, recordsByUsername, recordsByTeam, recordsByTimestamp, playerStats, leaderboard, filePath, gson
    - Implement constructor that loads from file
    - Implement `loadFromFile()` method
    - Handle missing or corrupted files gracefully
    - Use ConcurrentHashMap for thread-safety
    - _Requirements: 2.2, 2.3, 2.4_

  - [ ] 4.2 Implement score record addition in ScoreRepository
    - Implement `addScoreRecord(record): void` method
    - Validate record using ScoreRecord model
    - Generate unique recordId (UUID)
    - Update all indexes (by username, team, timestamp)
    - Update player statistics
    - Persist to file immediately
    - _Requirements: 1.1, 1.2, 1.3, 1.4, 1.5, 1.6, 2.1, 2.5_

  - [ ] 4.3 Implement score history retrieval in ScoreRepository
    - Implement `getScoreHistory(username): List<ScoreRecord>` method
    - Return records sorted by timestamp (newest first)
    - Return empty list if player has no records
    - Include all fields in returned records
    - _Requirements: 3.1, 3.2, 3.3, 3.4_

  - [ ] 4.4 Implement player statistics retrieval in ScoreRepository
    - Implement `getPlayerStatistics(username): PlayerStatistics` method
    - Calculate total games, average score, total wins, win rate
    - Use cached statistics if available
    - Return null if player has no games
    - _Requirements: 3.5_

  - [ ] 4.5 Implement file persistence in ScoreRepository
    - Implement `saveToFile()` method using Gson
    - Serialize all records to JSON format
    - Create scores.json if it doesn't exist
    - Handle file I/O errors gracefully
    - _Requirements: 2.1, 2.5_

  - [ ]* 4.6 Write property test for Score Repository
    - **Property 1: Score Record Creation Persists**
    - **Property 3: Score History Sorted by Timestamp**
    - **Property 6: Statistics Calculation Accurate**
    - **Property 8: Score Persistence Round Trip**
    - **Property 9: File Corruption Resilience**
    - **Property 10: Data Integrity with Multiple Records**
    - **Property 11: Concurrent Score Recording**
    - **Validates: Requirements 1.1, 1.2, 1.3, 1.4, 1.5, 1.6, 2.1, 2.2, 2.3, 2.4, 2.5, 3.1, 3.2, 3.3, 3.4, 3.5**

  - [ ]* 4.7 Write unit tests for ScoreRepository
    - Test add score record
    - Test retrieve score history
    - Test calculate player statistics
    - Test file loading and saving
    - Test missing file handling
    - Test corrupted JSON handling
    - Test concurrent additions
    - _Requirements: 1.1, 1.2, 1.3, 1.4, 1.5, 1.6, 2.1, 2.2, 2.3, 2.4, 2.5, 3.1, 3.2, 3.3, 3.4, 3.5_

- [ ] 5. Implement Leaderboard Manager
  - [ ] 5.1 Create LeaderboardManager class
    - Implement fields: scoreRepository, leaderboard, leaderboardLastUpdated, cacheExpiration
    - Implement constructor: `LeaderboardManager(scoreRepository)`
    - _Requirements: 4.1, 4.2_

  - [ ] 5.2 Implement leaderboard generation in LeaderboardManager
    - Implement `getLeaderboard(): List<PlayerStatistics>` method
    - Return cached leaderboard if valid
    - Otherwise, generate new leaderboard
    - Sort by total score (highest first)
    - Include: username, total score, games played, average score, win rate
    - Exclude players with no games
    - _Requirements: 4.1, 4.2, 4.5_

  - [ ] 5.3 Implement filtered leaderboard in LeaderboardManager
    - Implement `getLeaderboard(timePeriod, limit): List<PlayerStatistics>` method
    - Support time periods: "all-time", "this-month", "this-week"
    - Support limit parameter (e.g., top 100)
    - Filter records by time period
    - Sort and limit results
    - _Requirements: 4.3, 4.4_

  - [ ] 5.4 Implement leaderboard caching in LeaderboardManager
    - Implement `updateLeaderboard(): void` method
    - Implement `isCacheValid(): boolean` method
    - Cache expires every 5 minutes
    - Update cache when expired
    - _Requirements: 8.2_

  - [ ]* 5.5 Write property test for Leaderboard
    - **Property 4: Leaderboard Ranking Correct**
    - **Property 5: Leaderboard Excludes Zero-Game Players**
    - **Validates: Requirements 4.1, 4.2, 4.3, 4.4, 4.5**

  - [ ]* 5.6 Write unit tests for LeaderboardManager
    - Test leaderboard generation
    - Test leaderboard sorting
    - Test zero-game player exclusion
    - Test time period filtering
    - Test limit parameter
    - Test caching
    - _Requirements: 4.1, 4.2, 4.3, 4.4, 4.5_

- [ ] 6. Implement Admin Monitoring
  - [ ] 6.1 Implement global statistics in ScoreRepository
    - Implement `getGlobalStatistics(): GlobalStatistics` method
    - Calculate: total games, total players, average score, most active players
    - _Requirements: 5.1_

  - [ ] 6.2 Implement player activity in ScoreRepository
    - Implement `getPlayerActivity(username): PlayerActivity` method
    - Return: username, last game timestamp, games in last 24 hours, games in last 7 days
    - _Requirements: 5.2_

  - [ ] 6.3 Implement admin player history in ScoreRepository
    - Implement `getAllPlayers(): List<String>` method
    - Return all player usernames
    - _Requirements: 5.3_

  - [ ] 6.4 Implement admin access control
    - Add role check to admin methods
    - Verify requester has Admin role before returning data
    - Throw exception if insufficient permissions
    - _Requirements: 5.4, 5.5_

  - [ ]* 6.5 Write property test for Admin Monitoring
    - **Property 12: Admin Access Control**
    - **Validates: Requirements 5.4**

  - [ ]* 6.6 Write unit tests for Admin Monitoring
    - Test global statistics calculation
    - Test player activity retrieval
    - Test admin access control
    - _Requirements: 5.1, 5.2, 5.3, 5.4, 5.5_

- [ ] 7. Implement Score Record Immutability and Audit Trail
  - [ ] 7.1 Implement immutability enforcement
    - Ensure ScoreRecord fields are final
    - Ensure no setters exist
    - Implement defensive copying in getters if needed
    - _Requirements: 7.1, 7.2, 7.3_

  - [ ] 7.2 Implement audit trail (optional for MVP)
    - Log all score record operations (create, read, delete)
    - Include timestamp and admin username for deletions
    - _Requirements: 7.4, 7.5_

  - [ ] 7.3 Implement score record deletion (admin only)
    - Implement `deleteScoreRecord(recordId, adminUsername): void` method
    - Verify admin role
    - Log deletion with admin username and timestamp
    - Remove from all indexes
    - Persist changes
    - _Requirements: 7.5_

  - [ ]* 7.4 Write property test for Immutability
    - **Property 2: Score Record Immutability**
    - **Validates: Requirements 7.1, 7.2, 7.3**

  - [ ]* 7.5 Write unit tests for Immutability
    - Test record immutability
    - Test defensive copying
    - Test deletion logging
    - _Requirements: 7.1, 7.2, 7.3, 7.4, 7.5_

- [ ] 8. Checkpoint - Ensure all tests pass
  - Run all unit tests for ScoreRecord, repository, and leaderboard
  - Run all property-based tests
  - Verify scores.json is created and populated correctly
  - Verify leaderboard generation works
  - Verify admin access control works
  - Ask the user if questions arise

- [ ] 9. Integrate Score Repository with Game Manager
  - [ ] 9.1 Add ScoreRepository instance to GameManager
    - Initialize ScoreRepository in GameManager constructor
    - Pass reference to GameManager
    - _Requirements: 1.1, 1.2_

  - [ ] 9.2 Implement score persistence in GameManager
    - When game ends, create ScoreRecord for each player
    - Include: username, score, team, gameType, timestamp, roomId
    - Call ScoreRepository.addScoreRecord() for each player
    - _Requirements: 1.1, 1.2, 1.3, 1.4, 1.5, 1.6, 8.5_

  - [ ]* 9.3 Write integration tests for Game Manager and Score Repository
    - Test game end persists scores
    - Test score records created correctly
    - Test concurrent score recording
    - _Requirements: 1.1, 1.2, 1.3, 1.4, 1.5, 1.6_

- [ ] 10. Integrate Leaderboard with ClientHandler
  - [ ] 10.1 Add LeaderboardManager instance to GameServer
    - Initialize LeaderboardManager in GameServer constructor
    - Pass ScoreRepository reference
    - _Requirements: 4.1, 4.2_

  - [ ] 10.2 Add leaderboard command to ClientHandler
    - Handle LEADERBOARD command from clients
    - Call LeaderboardManager.getLeaderboard()
    - Send leaderboard to client
    - _Requirements: 4.1, 4.2, 4.3, 4.4_

  - [ ] 10.3 Add player statistics command to ClientHandler
    - Handle STATS command from clients
    - Call ScoreRepository.getPlayerStatistics()
    - Send statistics to client
    - _Requirements: 3.1, 3.2, 3.3, 3.4, 3.5_

  - [ ]* 10.4 Write integration tests for ClientHandler leaderboard
    - Test leaderboard command
    - Test statistics command
    - Test admin monitoring commands
    - _Requirements: 3.1, 3.2, 3.3, 3.4, 3.5, 4.1, 4.2, 4.3, 4.4, 5.1, 5.2, 5.3, 5.4, 5.5_

- [ ] 11. Create sample scores data
  - [ ] 11.1 Create initial scores.json with sample records
    - Add score records from multiple players
    - Add records with various scores and teams
    - Ensure valid JSON format
    - _Requirements: 2.1, 2.5_

  - [ ] 11.2 Verify scores.json is in correct location
    - Ensure scores.json is in data/ folder
    - Verify file is readable by ScoreRepository
    - _Requirements: 2.1_

- [ ] 12. Final checkpoint - Ensure all tests pass
  - Run all unit tests
  - Run all property-based tests
  - Run integration tests
  - Verify score persistence works end-to-end
  - Verify leaderboard generation works
  - Verify admin monitoring works
  - Ask the user if questions arise

## Notes

- Tasks marked with `*` are optional and can be skipped for faster MVP
- Each task references specific requirements for traceability
- Checkpoints ensure incremental validation
- Property tests validate universal correctness properties
- Unit tests validate specific examples and edge cases
- All code should follow Java conventions and be well-documented
- Use ConcurrentHashMap for thread-safe score storage
- Leaderboard cache expires every 5 minutes
- Maximum score per game: 1000 points
- Score records are immutable after creation

