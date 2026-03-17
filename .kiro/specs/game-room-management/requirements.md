# Requirements Document: Game Room Management

## Introduction

The Game Room Management system handles the creation, management, and lifecycle of game rooms where players compete in trivia rounds. It manages player joining, team assignment, question distribution, answer collection, and scoring. This system ensures fair gameplay with balanced teams and tracks game state throughout each round.

## Glossary

- **Game_Room**: An instance of a trivia game with multiple players
- **Room_ID**: Unique identifier for a game room
- **Player**: An authenticated user participating in a game
- **Team**: A group of players competing together (Team A or Team B)
- **Round**: A single trivia question with all players answering
- **Game_State**: Current state of the room (Waiting, Playing, Finished)
- **Answer**: A player's response to a question (A, B, C, or D)
- **Score**: Points earned by a player or team
- **Game_Manager**: Service managing game room lifecycle and logic
- **Room_Repository**: Service storing and retrieving game room data
- **PUBLIC_ROOM**: A room that accepts new players joining
- **PRIVATE_ROOM**: A room with a fixed set of players

## Requirements

### Requirement 1: Game Room Creation

**User Story:** As a player, I want to create a game room, so that I can start a new game with other players.

#### Acceptance Criteria

1. WHEN a player requests to create a game room, THE Game_Manager SHALL create a new room with a unique Room_ID
2. WHEN a game room is created, THE Game_Manager SHALL set the room state to "Waiting"
3. WHEN a game room is created, THE Game_Manager SHALL add the creator as the first player (room owner)
4. WHEN a game room is created, THE Game_Manager SHALL initialize an empty list of players
5. WHEN a game room is created, THE Game_Manager SHALL return the Room_ID to the player
6. WHEN a game room is created, THE Game_Manager SHALL set the room type (PUBLIC or PRIVATE)

### Requirement 2: Player Joining

**User Story:** As a player, I want to join an existing game room, so that I can play with other players.

#### Acceptance Criteria

1. WHEN a player requests to join a PUBLIC room, THE Game_Manager SHALL add the player to the room's player list
2. WHEN a player joins a room, THE Game_Manager SHALL assign the player to a team (Team A or Team B) to balance teams
3. WHEN a player joins a room, THE Game_Manager SHALL return a confirmation with the Room_ID and assigned team
4. WHEN a player attempts to join a room that does not exist, THE Game_Manager SHALL return an error
5. WHEN a player attempts to join a room that is already playing, THE Game_Manager SHALL return an error
6. WHEN a player attempts to join a room they are already in, THE Game_Manager SHALL return an error
7. WHEN a player joins a room, THE Game_Manager SHALL notify all other players in the room of the new player

### Requirement 3: Team Balancing

**User Story:** As a game designer, I want teams to be balanced, so that games are fair.

#### Acceptance Criteria

1. WHEN a player joins a room, THE Game_Manager SHALL assign them to the team with fewer players
2. WHEN teams have equal players, THE Game_Manager SHALL assign the new player to Team A
3. WHEN a player leaves a room, THE Game_Manager SHALL rebalance teams if necessary
4. THE Game_Manager SHALL maintain a maximum team size (e.g., 5 players per team)
5. WHEN a team reaches maximum size, THE Game_Manager SHALL assign new players to the other team
6. WHEN both teams are full, THE Game_Manager SHALL reject new player joins

### Requirement 4: Game Start

**User Story:** As a room owner, I want to start a game when ready, so that the game round begins.

#### Acceptance Criteria

1. WHEN a room owner requests to start the game, THE Game_Manager SHALL verify at least 2 players are in the room
2. WHEN a room owner requests to start the game, THE Game_Manager SHALL change the room state to "Playing"
3. WHEN a game starts, THE Game_Manager SHALL fetch the first question from the Question_Repository
4. WHEN a game starts, THE Game_Manager SHALL initialize a timer for the round (e.g., 30 seconds)
5. WHEN a game starts, THE Game_Manager SHALL notify all players that the game has started and send the first question
6. WHEN a game starts, THE Game_Manager SHALL reset all player answers for the new round

### Requirement 5: Question Distribution

**User Story:** As a game system, I want to distribute questions to all players, so that everyone sees the same question.

#### Acceptance Criteria

1. WHEN a round starts, THE Game_Manager SHALL fetch a random question from the Question_Repository
2. WHEN a question is fetched, THE Game_Manager SHALL send the question to all players in the room
3. WHEN a question is sent, THE Game_Manager SHALL include the question text, choices, and question ID
4. WHEN a question is sent, THE Game_Manager SHALL NOT include the correct answer
5. WHEN all players have answered or the timer expires, THE Game_Manager SHALL fetch the next question
6. WHEN no more questions are available, THE Game_Manager SHALL end the game round

### Requirement 6: Answer Collection

**User Story:** As a player, I want to submit my answer to a question, so that my response is recorded.

#### Acceptance Criteria

1. WHEN a player submits an answer, THE Game_Manager SHALL record the answer with the player's username and question ID
2. WHEN a player submits an answer, THE Game_Manager SHALL validate the answer is one of: A, B, C, or D
3. WHEN a player submits an invalid answer, THE Game_Manager SHALL return an error and not record the answer
4. WHEN a player submits an answer after the timer expires, THE Game_Manager SHALL reject the answer
5. WHEN a player submits multiple answers to the same question, THE Game_Manager SHALL use the last submitted answer
6. WHEN all players have submitted answers or the timer expires, THE Game_Manager SHALL evaluate answers and award points

### Requirement 7: Scoring

**User Story:** As a player, I want to earn points for correct answers, so that I can compete fairly.

#### Acceptance Criteria

1. WHEN an answer is evaluated, THE Game_Manager SHALL compare it to the correct answer
2. WHEN a player's answer is correct, THE Game_Manager SHALL award points to that player (e.g., 10 points)
3. WHEN a player's answer is correct, THE Game_Manager SHALL also award points to their team
4. WHEN a player's answer is incorrect, THE Game_Manager SHALL award 0 points
4. WHEN a player does not submit an answer, THE Game_Manager SHALL award 0 points
5. WHEN a round ends, THE Game_Manager SHALL calculate team scores as the sum of all team members' points
6. WHEN a game ends, THE Game_Manager SHALL determine the winning team (highest score)

### Requirement 8: Game End

**User Story:** As a player, I want to know when the game ends and see final scores, so that I can see the results.

#### Acceptance Criteria

1. WHEN all rounds are complete, THE Game_Manager SHALL change the room state to "Finished"
2. WHEN a game ends, THE Game_Manager SHALL calculate final scores for all players and teams
3. WHEN a game ends, THE Game_Manager SHALL determine the winning team
4. WHEN a game ends, THE Game_Manager SHALL send final results to all players including individual and team scores
5. WHEN a game ends, THE Game_Manager SHALL persist the game results to the Score_Repository
6. WHEN a game ends, THE Game_Manager SHALL allow players to leave the room

### Requirement 9: Player Disconnection

**User Story:** As a system, I want to handle player disconnections gracefully, so that the game continues.

#### Acceptance Criteria

1. WHEN a player disconnects, THE Game_Manager SHALL remove the player from the room
2. WHEN a player disconnects, THE Game_Manager SHALL rebalance teams
3. WHEN a player disconnects during a round, THE Game_Manager SHALL treat their answer as not submitted
4. WHEN all players disconnect, THE Game_Manager SHALL end the game and clean up the room
5. WHEN a room owner disconnects, THE Game_Manager SHALL assign a new owner from remaining players
6. WHEN a room becomes empty, THE Game_Manager SHALL delete the room

### Requirement 10: Room Cleanup

**User Story:** As a system operator, I want inactive rooms to be cleaned up, so that resources are not wasted.

#### Acceptance Criteria

1. WHEN a room is in "Waiting" state for more than 5 minutes with no activity, THE Game_Manager SHALL mark it for cleanup
2. WHEN a room is marked for cleanup, THE Game_Manager SHALL notify remaining players and close the room
3. WHEN a room is closed, THE Game_Manager SHALL remove it from the active rooms list
4. WHEN a room is closed, THE Game_Manager SHALL persist any game results to the Score_Repository

