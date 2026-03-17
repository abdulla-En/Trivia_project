# Design Document: Question Management & Lookup Service

## Overview

The Question Management system provides centralized storage and retrieval of trivia questions. The Lookup Server maintains a repository of questions with filtering capabilities by category and difficulty. The Game Server connects to the Lookup Server to fetch random questions for game rounds. The system uses JSON file storage and supports in-memory caching for performance.

## Architecture

```
┌─────────────────────────────────────────────────────────┐
│           Question Management Layer                      │
├─────────────────────────────────────────────────────────┤
│                                                           │
│  ┌──────────────────┐         ┌──────────────────┐      │
│  │  Question_Model  │         │ Question_Repo    │      │
│  │  (Validation)    │◄────────┤  (Persistence)   │      │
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
│                            │ questions.json   │          │
│                            │  (File Storage)  │          │
│                            └──────────────────┘          │
│                                                           │
│  ┌──────────────────┐         ┌──────────────────┐      │
│  │  Lookup_Server   │◄────────┤  Game_Server     │      │
│  │  (Question Svc)  │         │  (Client)        │      │
│  └──────────────────┘         └──────────────────┘      │
│                                                           │
└─────────────────────────────────────────────────────────┘
```

## Components and Interfaces

### Component 1: Question Model

**Responsibility**: Represent a question entity with validation logic

**Class**: `Question`

**Fields**:
- `id: String` - Unique identifier
- `text: String` - Question text, 1-500 characters
- `category: String` - Category name, 1-50 characters
- `difficulty: String` - One of "Easy", "Medium", "Hard"
- `choices: List<String>` - Exactly 4 answer choices, each 1-200 characters
- `correctAnswer: String` - One of "A", "B", "C", "D"

**Methods**:
- `Question(id, text, category, difficulty, choices, correctAnswer)` - Constructor with validation
- `isValid(): boolean` - Validates all fields
- `getValidationErrors(): List<String>` - Returns validation errors
- `getId(): String`
- `getText(): String`
- `getCategory(): String`
- `getDifficulty(): String`
- `getChoices(): List<String>`
- `getCorrectAnswer(): String`

**Validation Rules**:
- Text: non-empty, max 500 characters
- Category: non-empty, max 50 characters
- Difficulty: must be "Easy", "Medium", or "Hard"
- Choices: exactly 4 strings, each 1-200 characters
- CorrectAnswer: must be "A", "B", "C", or "D"

### Component 2: Question Repository

**Responsibility**: Manage persistence and retrieval of questions

**Class**: `QuestionRepository`

**Fields**:
- `questions: Map<String, Question>` - In-memory cache (id → Question)
- `questionsByCategory: Map<String, List<Question>>` - Index by category
- `questionsByDifficulty: Map<String, List<Question>>` - Index by difficulty
- `filePath: String` - Path to questions.json
- `gson: Gson` - JSON serializer/deserializer

**Methods**:
- `QuestionRepository(filePath)` - Constructor, loads questions from file
- `addQuestion(question): void` - Add question to repository
- `getRandomQuestion(): Question` - Get random question
- `getRandomQuestion(category): Question` - Get random question by category
- `getRandomQuestion(difficulty): Question` - Get random question by difficulty
- `getRandomQuestion(category, difficulty): Question` - Get random question by both
- `getAllQuestions(): List<Question>` - Get all questions
- `getQuestionsByCategory(category): List<Question>` - Get all questions in category
- `getQuestionsByDifficulty(difficulty): List<Question>` - Get all questions with difficulty
- `saveToFile(): void` - Persist all questions to questions.json
- `loadFromFile(): void` - Load questions from questions.json
- `getCategories(): Set<String>` - Get all available categories
- `getDifficulties(): Set<String>` - Get all available difficulties

**Error Handling**:
- Invalid question → throws `ValidationException`
- File I/O errors → logs error, initializes empty question list
- Corrupted JSON → logs error, initializes empty question list
- No matching questions → returns null

### Component 3: Lookup Server

**Responsibility**: Serve questions to game servers

**Class**: `LookupServer`

**Fields**:
- `port: int` - Server port (e.g., 55556)
- `questionRepository: QuestionRepository` - Question data store
- `serverSocket: ServerSocket` - TCP server socket

**Methods**:
- `LookupServer(port, questionRepository)` - Constructor
- `start(): void` - Start server and listen for connections
- `handleRequest(request): String` - Process question request and return JSON response
- `stop(): void` - Shutdown server

**Request Format** (JSON):
```json
{
  "action": "getRandomQuestion",
  "category": "Science",
  "difficulty": "Medium"
}
```

**Response Format** (JSON):
```json
{
  "success": true,
  "question": {
    "id": "q123",
    "text": "What is the capital of France?",
    "category": "Geography",
    "difficulty": "Easy",
    "choices": ["Paris", "London", "Berlin", "Madrid"],
    "correctAnswer": "A"
  }
}
```

### Component 4: Game Server Question Client

**Responsibility**: Connect to Lookup Server and fetch questions

**Class**: `QuestionClient`

**Fields**:
- `lookupServerHost: String` - Lookup server hostname
- `lookupServerPort: int` - Lookup server port
- `socket: Socket` - Connection to lookup server
- `gson: Gson` - JSON serializer/deserializer

**Methods**:
- `QuestionClient(host, port)` - Constructor
- `connect(): void` - Establish connection to lookup server
- `getRandomQuestion(): Question` - Request random question
- `getRandomQuestion(category): Question` - Request by category
- `getRandomQuestion(difficulty): Question` - Request by difficulty
- `getRandomQuestion(category, difficulty): Question` - Request by both
- `disconnect(): void` - Close connection
- `isConnected(): boolean` - Check connection status

## Data Models

### Question Entity

```
Question {
  id: String (PK, unique)
  text: String (1-500 chars)
  category: String (1-50 chars)
  difficulty: String (enum: "Easy" | "Medium" | "Hard")
  choices: List<String> (exactly 4 items, each 1-200 chars)
  correctAnswer: String (enum: "A" | "B" | "C" | "D")
}
```

### Storage Format (questions.json)

```json
{
  "questions": [
    {
      "id": "q1",
      "text": "What is the capital of France?",
      "category": "Geography",
      "difficulty": "Easy",
      "choices": ["Paris", "London", "Berlin", "Madrid"],
      "correctAnswer": "A"
    }
  ]
}
```

## Correctness Properties

A property is a characteristic or behavior that should hold true across all valid executions of a system—essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.

### Property 1: Question Retrieval Returns Valid Question

**For any** question stored in the repository, retrieving it should return a question with all fields intact and valid.

**Validates: Requirements 3.1, 3.6**

### Property 2: Random Question Respects Category Filter

**For any** category C in the repository, requesting a random question with category C should return a question where category equals C.

**Validates: Requirements 3.2, 3.4**

### Property 3: Random Question Respects Difficulty Filter

**For any** difficulty D in the repository, requesting a random question with difficulty D should return a question where difficulty equals D.

**Validates: Requirements 3.3, 3.4**

### Property 4: Combined Filters Work Correctly

**For any** category C and difficulty D, requesting a random question with both should return a question matching both criteria.

**Validates: Requirements 3.4**

### Property 5: No Questions Available Returns Null

**For any** category or difficulty combination with no matching questions, the request should return null.

**Validates: Requirements 3.5**

### Property 6: Question Validation Enforcement

**For any** invalid question (invalid text, category, difficulty, choices, or correctAnswer), attempting to add it should fail with a validation error.

**Validates: Requirements 4.1, 4.2, 4.3, 4.4, 4.5, 4.6**

### Property 7: Question Persistence Round Trip

**For any** set of questions persisted to questions.json, loading from the file should produce an equivalent set with all fields intact.

**Validates: Requirements 2.1, 2.2, 2.5**

### Property 8: File Corruption Resilience

**When** questions.json is missing, corrupted, or unreadable, the system should initialize with an empty question list and continue operating.

**Validates: Requirements 2.3**

### Property 9: Data Integrity with Multiple Questions

**For any** sequence of question additions, the final persisted state should contain exactly those questions with no data loss or duplication.

**Validates: Requirements 2.4**

### Property 10: Lookup Server Responds with Valid JSON

**For any** valid question request to the Lookup Server, the response should be valid JSON containing a question with all required fields.

**Validates: Requirements 5.2, 5.3, 5.4**

### Property 11: Game Server Receives Correct Question

**For any** question request from Game Server to Lookup Server, the received question should match the request criteria (category/difficulty).

**Validates: Requirements 5.3, 5.4**

## Error Handling

**Question Validation Errors**:
- Invalid text → "Question text must be 1-500 characters"
- Invalid category → "Category must be 1-50 characters"
- Invalid difficulty → "Difficulty must be 'Easy', 'Medium', or 'Hard'"
- Invalid choices → "Choices must be exactly 4 non-empty strings, each 1-200 characters"
- Invalid correctAnswer → "Correct answer must be 'A', 'B', 'C', or 'D'"

**Retrieval Errors**:
- No matching questions → return null
- Repository empty → return null

**File Errors**:
- Missing questions.json → Initialize empty list, create file on first save
- Corrupted JSON → Log error, initialize empty list
- Permission denied → Log error, attempt to continue with in-memory cache

**Network Errors**:
- Lookup server unavailable → Log error, retry with exponential backoff
- Connection timeout → Return null, attempt reconnection
- Invalid response → Log error, return null

## Testing Strategy

### Unit Tests

Unit tests verify specific examples and edge cases:

1. **Question Model Validation**
   - Valid question creation succeeds
   - Invalid text is rejected
   - Invalid category is rejected
   - Invalid difficulty is rejected
   - Invalid choices are rejected
   - Invalid correctAnswer is rejected

2. **Question Repository**
   - Add question succeeds
   - Retrieve random question works
   - Filter by category works
   - Filter by difficulty works
   - Combined filters work
   - No matching questions returns null
   - File persistence works
   - Missing file handled gracefully
   - Corrupted JSON handled gracefully

3. **Lookup Server**
   - Server starts and listens
   - Responds to valid requests
   - Applies category filter
   - Applies difficulty filter
   - Returns valid JSON

4. **Question Client**
   - Connects to lookup server
   - Requests random question
   - Requests with filters
   - Handles connection errors

### Property-Based Tests

Property-based tests verify universal properties across many generated inputs.

**Configuration**:
- Minimum 100 iterations per property test
- Generate random valid questions with various categories and difficulties
- Generate edge cases: boundary lengths, special characters
- Each test tagged with property number and requirements reference

**Test Tags Format**:
```
Feature: question-management, Property 1: Question Retrieval Returns Valid Question
Feature: question-management, Property 2: Random Question Respects Category Filter
Feature: question-management, Property 3: Random Question Respects Difficulty Filter
Feature: question-management, Property 4: Combined Filters Work Correctly
Feature: question-management, Property 5: No Questions Available Returns Null
Feature: question-management, Property 6: Question Validation Enforcement
Feature: question-management, Property 7: Question Persistence Round Trip
Feature: question-management, Property 8: File Corruption Resilience
Feature: question-management, Property 9: Data Integrity with Multiple Questions
Feature: question-management, Property 10: Lookup Server Responds with Valid JSON
Feature: question-management, Property 11: Game Server Receives Correct Question
```

**Property Test Library**: Use jqwik or similar Java property-based testing framework

