# Implementation Plan: Question Management & Lookup Service

## Overview

This implementation plan breaks down the Question Management system into discrete coding tasks. The approach builds on previous systems: first implement the Question model with validation, then the repository, then the Lookup Server, and finally integrate with Game Server. Each task builds on previous work with no orphaned code.

## Tasks

- [ ] 1. Set up question management project structure
  - Create package structure: `org.game.question.model`, `org.game.question.repository`, `org.game.lookup.server`, `org.game.lookup.client`
  - Create custom exception classes: `QuestionValidationException`, `LookupServerException`
  - _Requirements: 1.1, 4.1_

- [ ] 2. Implement Question Model with validation
  - [ ] 2.1 Create Question class with fields
    - Implement fields: id, text, category, difficulty, choices, correctAnswer
    - Implement constructor with all fields
    - Implement getters for all fields
    - _Requirements: 1.1, 1.2, 1.3, 1.4, 1.5, 1.6, 1.7_

  - [ ] 2.2 Implement validation logic in Question class
    - Implement `isValid(): boolean` method
    - Implement `getValidationErrors(): List<String>` method
    - Validate text: 1-500 characters
    - Validate category: 1-50 characters
    - Validate difficulty: "Easy", "Medium", or "Hard"
    - Validate choices: exactly 4 strings, each 1-200 characters
    - Validate correctAnswer: "A", "B", "C", or "D"
    - _Requirements: 4.1, 4.2, 4.3, 4.4, 4.5, 4.6_

  - [ ]* 2.3 Write property test for Question Model validation
    - **Property 6: Question Validation Enforcement**
    - **Validates: Requirements 4.1, 4.2, 4.3, 4.4, 4.5, 4.6**

  - [ ]* 2.4 Write unit tests for Question Model
    - Test valid question creation
    - Test invalid text
    - Test invalid category
    - Test invalid difficulty
    - Test invalid choices
    - Test invalid correctAnswer
    - _Requirements: 1.4, 1.5, 1.6, 1.7_

- [ ] 3. Implement Question Repository with file persistence
  - [ ] 3.1 Create QuestionRepository class with in-memory cache
    - Implement `questions: Map<String, Question>` field
    - Implement `questionsByCategory: Map<String, List<Question>>` index
    - Implement `questionsByDifficulty: Map<String, List<Question>>` index
    - Implement constructor that loads from file
    - Implement `loadFromFile()` method
    - Handle missing or corrupted files gracefully
    - _Requirements: 2.2, 2.3, 3.1_

  - [ ] 3.2 Implement question addition in QuestionRepository
    - Implement `addQuestion(question): void` method
    - Validate question using Question model
    - Update all indexes (by id, category, difficulty)
    - Persist to file immediately
    - _Requirements: 2.1, 2.5_

  - [ ] 3.3 Implement random question retrieval in QuestionRepository
    - Implement `getRandomQuestion(): Question` method
    - Implement `getRandomQuestion(category): Question` method
    - Implement `getRandomQuestion(difficulty): Question` method
    - Implement `getRandomQuestion(category, difficulty): Question` method
    - Use indexes for efficient filtering
    - Return null if no matching questions
    - _Requirements: 3.1, 3.2, 3.3, 3.4, 3.5, 3.6_

  - [ ] 3.4 Implement utility methods in QuestionRepository
    - Implement `getAllQuestions(): List<Question>` method
    - Implement `getQuestionsByCategory(category): List<Question>` method
    - Implement `getQuestionsByDifficulty(difficulty): List<Question>` method
    - Implement `getCategories(): Set<String>` method
    - Implement `getDifficulties(): Set<String>` method
    - _Requirements: 3.1, 3.6_

  - [ ] 3.5 Implement file persistence in QuestionRepository
    - Implement `saveToFile()` method using Gson
    - Serialize questions to JSON format
    - Create questions.json if it doesn't exist
    - Handle file I/O errors gracefully
    - _Requirements: 2.1, 2.5_

  - [ ]* 3.6 Write property test for Question Repository
    - **Property 1: Question Retrieval Returns Valid Question**
    - **Property 2: Random Question Respects Category Filter**
    - **Property 3: Random Question Respects Difficulty Filter**
    - **Property 4: Combined Filters Work Correctly**
    - **Property 5: No Questions Available Returns Null**
    - **Property 7: Question Persistence Round Trip**
    - **Property 8: File Corruption Resilience**
    - **Property 9: Data Integrity with Multiple Questions**
    - **Validates: Requirements 2.1, 2.2, 2.3, 2.4, 2.5, 3.1, 3.2, 3.3, 3.4, 3.5, 3.6**

  - [ ]* 3.7 Write unit tests for QuestionRepository
    - Test add question
    - Test retrieve random question
    - Test filter by category
    - Test filter by difficulty
    - Test combined filters
    - Test no matching questions
    - Test file loading and saving
    - Test missing file handling
    - Test corrupted JSON handling
    - _Requirements: 2.1, 2.2, 2.3, 2.4, 2.5, 3.1, 3.2, 3.3, 3.4, 3.5, 3.6_

- [ ] 4. Checkpoint - Ensure all tests pass
  - Run all unit tests for Question model and repository
  - Run all property-based tests
  - Verify questions.json is created and populated correctly
  - Ensure all validation rules are enforced
  - Ask the user if questions arise

- [ ] 5. Implement Lookup Server
  - [ ] 5.1 Create LookupServer class
    - Implement fields: port, questionRepository, serverSocket
    - Implement constructor: `LookupServer(port, questionRepository)`
    - _Requirements: 5.1_

  - [ ] 5.2 Implement server startup and request handling
    - Implement `start(): void` method to listen for connections
    - Implement `handleRequest(request): String` method to process JSON requests
    - Parse request JSON to extract action, category, difficulty
    - Call QuestionRepository methods based on request
    - Return response JSON with question or error
    - _Requirements: 5.1, 5.2, 5.3, 5.4_

  - [ ] 5.3 Implement server shutdown
    - Implement `stop(): void` method to gracefully shutdown
    - Close server socket and client connections
    - _Requirements: 5.1_

  - [ ]* 5.4 Write unit tests for LookupServer
    - Test server startup
    - Test request handling
    - Test response format
    - Test category filter
    - Test difficulty filter
    - _Requirements: 5.1, 5.2, 5.3, 5.4_

- [ ] 6. Implement Question Client for Game Server
  - [ ] 6.1 Create QuestionClient class
    - Implement fields: lookupServerHost, lookupServerPort, socket, gson
    - Implement constructor: `QuestionClient(host, port)`
    - _Requirements: 5.1_

  - [ ] 6.2 Implement connection management
    - Implement `connect(): void` method to establish connection
    - Implement `disconnect(): void` method to close connection
    - Implement `isConnected(): boolean` method to check status
    - Handle connection errors gracefully
    - _Requirements: 5.1, 5.4_

  - [ ] 6.3 Implement question request methods
    - Implement `getRandomQuestion(): Question` method
    - Implement `getRandomQuestion(category): Question` method
    - Implement `getRandomQuestion(difficulty): Question` method
    - Implement `getRandomQuestion(category, difficulty): Question` method
    - Serialize requests to JSON
    - Deserialize responses from JSON
    - _Requirements: 5.2, 5.3, 5.4_

  - [ ]* 6.4 Write unit tests for QuestionClient
    - Test connection
    - Test request/response
    - Test category filter
    - Test difficulty filter
    - Test connection errors
    - _Requirements: 5.1, 5.2, 5.3, 5.4_

- [ ] 7. Checkpoint - Ensure all tests pass
  - Run all unit tests for Lookup Server and Question Client
  - Verify server/client communication works
  - Test question retrieval with filters
  - Ask the user if questions arise

- [ ] 8. Create sample questions data
  - [ ] 8.1 Create initial questions.json with sample questions
    - Add questions from multiple categories (Geography, Science, History, Sports)
    - Add questions with different difficulties (Easy, Medium, Hard)
    - Ensure valid JSON format
    - _Requirements: 2.1, 2.5_

  - [ ] 8.2 Verify questions.json is in correct location
    - Ensure questions.json is in src/main/java/org/game/lookup/data/ folder
    - Verify file is readable by QuestionRepository
    - _Requirements: 2.1_

- [ ] 9. Integrate Lookup Server with Game Server
  - [ ] 9.1 Add Lookup Server startup to main
    - Create LookupServer instance in lookup server main
    - Load questions from questions.json
    - Start server on port 55556
    - _Requirements: 5.1_

  - [ ] 9.2 Add Question Client to Game Server
    - Create QuestionClient instance in GameServer
    - Connect to Lookup Server on startup
    - Make client accessible to GameManager
    - _Requirements: 5.1, 5.2, 5.3, 5.4_

  - [ ]* 9.3 Write integration tests for server/client communication
    - Test Lookup Server startup
    - Test Game Server connection
    - Test question retrieval
    - Test filters work end-to-end
    - _Requirements: 5.1, 5.2, 5.3, 5.4_

- [ ] 10. Final checkpoint - Ensure all tests pass
  - Run all unit tests
  - Run all property-based tests
  - Run integration tests
  - Verify Lookup Server and Game Server communicate correctly
  - Ask the user if questions arise

## Notes

- Tasks marked with `*` are optional and can be skipped for faster MVP
- Each task references specific requirements for traceability
- Checkpoints ensure incremental validation
- Property tests validate universal correctness properties
- Unit tests validate specific examples and edge cases
- All code should follow Java conventions and be well-documented
- Lookup Server runs on port 55556 (Game Server on 55555)

