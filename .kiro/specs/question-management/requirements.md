# Requirements Document: Question Management & Lookup Service

## Introduction

The Question Management system provides centralized storage and retrieval of trivia questions. The Lookup Server maintains a repository of questions organized by category and difficulty level. The Game Server connects to the Lookup Server as a client to fetch random questions for game rounds. This system ensures consistent question data across all game sessions and supports filtering by category and difficulty.

## Glossary

- **Question**: A trivia question entity with text, category, difficulty, choices, and correct answer
- **Category**: Classification of questions (e.g., "Science", "History", "Sports")
- **Difficulty**: Question complexity level (e.g., "Easy", "Medium", "Hard")
- **Choice**: One of multiple answer options (A, B, C, D)
- **Correct_Answer**: The letter (A, B, C, or D) of the correct choice
- **Lookup_Server**: Service that stores and serves questions
- **Game_Server**: Client that requests questions from Lookup Server
- **Question_Repository**: Service managing question persistence
- **questions.json**: JSON file storing all questions in the lookup server data folder
- **Random_Question**: A question selected randomly from the repository, optionally filtered by category/difficulty

## Requirements

### Requirement 1: Question Data Model

**User Story:** As a system architect, I want a well-defined question data model, so that questions are consistently structured and validated.

#### Acceptance Criteria

1. THE Question_Model SHALL contain fields: id, text, category, difficulty, choices (array of 4 strings), and correctAnswer
2. THE Question_Model SHALL enforce id as a unique identifier (Primary Key)
3. THE Question_Model SHALL restrict correctAnswer to exactly one of: "A", "B", "C", or "D"
4. THE Question_Model SHALL validate that text is non-empty and at most 500 characters
5. THE Question_Model SHALL validate that category is non-empty and at most 50 characters
6. THE Question_Model SHALL validate that difficulty is one of: "Easy", "Medium", or "Hard"
7. THE Question_Model SHALL validate that choices is an array of exactly 4 non-empty strings, each at most 200 characters

### Requirement 2: Question Storage and Persistence

**User Story:** As a lookup server operator, I want questions to persist across server restarts, so that the question database is not lost.

#### Acceptance Criteria

1. WHEN questions are added or modified, THE Question_Repository SHALL write all question data to questions.json in valid JSON format
2. WHEN the lookup server starts, THE Question_Repository SHALL load all questions from questions.json into memory
3. WHEN questions.json is corrupted or missing, THE Question_Repository SHALL handle the error gracefully and initialize with an empty question list
4. WHEN multiple questions are stored, THE Question_Repository SHALL maintain data integrity with no data loss or duplication
5. THE Question_Repository SHALL serialize question objects to JSON format with all required fields

### Requirement 3: Question Retrieval

**User Story:** As a game server, I want to retrieve questions by category and difficulty, so that I can fetch appropriate questions for game rounds.

#### Acceptance Criteria

1. WHEN a request is made for a random question, THE Question_Repository SHALL return a random question from the repository
2. WHEN a request is made for a random question with a specific category, THE Question_Repository SHALL return a random question from that category
3. WHEN a request is made for a random question with a specific difficulty, THE Question_Repository SHALL return a random question with that difficulty level
4. WHEN a request is made for a random question with both category and difficulty, THE Question_Repository SHALL return a random question matching both criteria
5. WHEN no questions match the requested criteria, THE Question_Repository SHALL return null or indicate no questions available
6. WHEN retrieving a question, THE Question_Repository SHALL return all question fields: id, text, category, difficulty, choices, and correctAnswer

### Requirement 4: Question Validation

**User Story:** As a system architect, I want comprehensive input validation, so that invalid questions cannot enter the system.

#### Acceptance Criteria

1. WHEN a question is created with invalid text (empty or exceeds 500 characters), THE Question_Model SHALL reject it with a validation error
2. WHEN a question is created with invalid category (empty or exceeds 50 characters), THE Question_Model SHALL reject it with a validation error
3. WHEN a question is created with invalid difficulty (not "Easy", "Medium", or "Hard"), THE Question_Model SHALL reject it with a validation error
4. WHEN a question is created with invalid choices (not exactly 4 strings, or empty strings), THE Question_Model SHALL reject it with a validation error
5. WHEN a question is created with invalid correctAnswer (not "A", "B", "C", or "D"), THE Question_Model SHALL reject it with a validation error
6. THE Question_Model SHALL provide clear error messages indicating which field failed validation

### Requirement 5: Lookup Server Communication

**User Story:** As a game server, I want to connect to the lookup server and fetch questions, so that I can provide questions to game rounds.

#### Acceptance Criteria

1. WHEN the game server starts, THE Game_Server SHALL establish a connection to the Lookup_Server
2. WHEN the game server requests a question, THE Lookup_Server SHALL respond with a question in JSON format
3. WHEN the game server requests a question with category and difficulty filters, THE Lookup_Server SHALL apply the filters and return a matching question
4. WHEN the lookup server is unavailable, THE Game_Server SHALL handle the error gracefully and retry or use cached questions
5. THE Game_Server SHALL serialize question requests to JSON format and deserialize responses

### Requirement 6: Question Uniqueness in Game Rounds

**User Story:** As a game designer, I want to ensure questions are not repeated within a single game round, so that players see diverse questions.

#### Acceptance Criteria

1. WHEN a game round is created, THE Game_Manager SHALL track which questions have been used in that round
2. WHEN requesting the next question in a round, THE Game_Manager SHALL exclude previously used questions from the selection
3. WHEN all questions have been used in a round, THE Game_Manager SHALL either end the round or reset the used questions list
4. THE Game_Manager SHALL maintain question uniqueness per round, not globally across all rounds

### Requirement 7: Question Difficulty Distribution

**User Story:** As a game designer, I want to control question difficulty distribution, so that game rounds have balanced difficulty.

#### Acceptance Criteria

1. WHEN a game round is configured, THE Game_Manager SHALL allow specifying difficulty preferences (e.g., 50% Easy, 30% Medium, 20% Hard)
2. WHEN requesting questions for a round, THE Game_Manager SHALL respect the difficulty distribution preferences
3. WHEN insufficient questions exist for a difficulty level, THE Game_Manager SHALL fall back to other difficulty levels
4. THE Game_Manager SHALL track difficulty distribution across the round to maintain balance

