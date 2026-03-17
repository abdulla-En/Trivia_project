# Lookup Server Architecture

## Current Implementation

### Where Questions Come From (Current)
```java
// GameServer.java - Line 35
questionRepository = new QuestionRepository("src/main/java/org/game/lookup/data/questions.json");
```

**Current Flow:**
1. GameServer initializes QuestionRepository
2. QuestionRepository loads questions from local JSON file
3. Questions are cached in memory (ConcurrentHashMap)
4. GameManager uses QuestionRepository to get random questions

**No external lookup server communication!**

---

## Original Design vs Current Implementation

### Original Design (from requirements)
- Separate Lookup Server (microservice)
- GameServer connects to Lookup Server as a client
- Lookup Server provides questions via API/RPC
- Decoupled architecture

### Current Implementation (Simplified)
- Questions stored in local JSON file
- Loaded on startup into memory
- No network communication needed
- Simpler, faster, suitable for MVP

---

## Where Lookup Server Communication Would Go

If you want to implement a separate lookup server, here's where the code would change:

### Option 1: HTTP REST API

**In GameServer.java (initializeServices method):**
```java
private void initializeServices() {
    System.out.println("Initializing services...");
    
    // Initialize repositories
    userRepository = new UserRepository("data/users.json");
    scoreRepository = new ScoreRepository("data/scores.json");
    
    // LOOKUP SERVER COMMUNICATION WOULD GO HERE
    // Instead of loading from local file:
    // questionRepository = new QuestionRepository("src/main/java/org/game/lookup/data/questions.json");
    
    // You would do:
    LookupServerClient lookupClient = new LookupServerClient("http://localhost:8080");
    questionRepository = new RemoteQuestionRepository(lookupClient);
    
    // Initialize services
    authService = new AuthService(userRepository);
    gameManager = new GameManager(questionRepository, scoreRepository);
    
    System.out.println("Services initialized successfully");
}
```

### Option 2: Socket-based Communication

```java
private void initializeServices() {
    System.out.println("Initializing services...");
    
    // Initialize repositories
    userRepository = new UserRepository("data/users.json");
    scoreRepository = new ScoreRepository("data/scores.json");
    
    // LOOKUP SERVER COMMUNICATION WOULD GO HERE
    LookupServerSocket lookupSocket = new LookupServerSocket("localhost", 9999);
    questionRepository = new RemoteQuestionRepository(lookupSocket);
    
    // Initialize services
    authService = new AuthService(userRepository);
    gameManager = new GameManager(questionRepository, scoreRepository);
    
    System.out.println("Services initialized successfully");
}
```

---

## Implementation Options

### Option 1: HTTP REST Client (Recommended)

**Create LookupServerClient.java:**
```java
public class LookupServerClient {
    private String baseUrl;
    
    public LookupServerClient(String baseUrl) {
        this.baseUrl = baseUrl;
    }
    
    public Question getRandomQuestion() {
        // HTTP GET /api/questions/random
        // Parse JSON response
        // Return Question object
    }
    
    public Question getRandomQuestion(String category) {
        // HTTP GET /api/questions/random?category=Science
    }
    
    public Question getRandomQuestion(String value, String filterType) {
        // HTTP GET /api/questions/random?filterType=category&value=Science
    }
}
```

**Create RemoteQuestionRepository.java:**
```java
public class RemoteQuestionRepository implements QuestionRepository {
    private LookupServerClient client;
    
    public RemoteQuestionRepository(LookupServerClient client) {
        this.client = client;
    }
    
    @Override
    public Question getRandomQuestion() {
        return client.getRandomQuestion();
    }
    
    @Override
    public Question getRandomQuestion(String value, String filterType) {
        return client.getRandomQuestion(value, filterType);
    }
    
    // ... other methods
}
```

### Option 2: Socket-based Communication

**Create LookupServerSocket.java:**
```java
public class LookupServerSocket {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    
    public LookupServerSocket(String host, int port) throws IOException {
        this.socket = new Socket(host, port);
        this.out = new PrintWriter(socket.getOutputStream(), true);
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
    }
    
    public Question getRandomQuestion() {
        out.println("GET_RANDOM_QUESTION");
        String response = in.readLine();
        return parseQuestion(response);
    }
    
    public Question getRandomQuestion(String value, String filterType) {
        out.println("GET_RANDOM_QUESTION|" + filterType + "|" + value);
        String response = in.readLine();
        return parseQuestion(response);
    }
}
```

---

## Current Architecture Diagram

```
┌─────────────────────────────────────────────────────────────┐
│                     Game Server (Port 55555)                │
├─────────────────────────────────────────────────────────────┤
│                                                               │
│  GameServer.initializeServices()                            │
│  ├─ UserRepository (data/users.json)                        │
│  ├─ AuthService                                             │
│  ├─ QuestionRepository (data/questions.json) ← LOCAL FILE   │
│  ├─ GameManager                                             │
│  └─ ScoreRepository (data/scores.json)                      │
│                                                               │
│  ClientHandler (per connection)                             │
│  └─ Uses GameManager → Uses QuestionRepository              │
│                                                               │
└─────────────────────────────────────────────────────────────┘
```

---

## Proposed Architecture with Lookup Server

```
┌──────────────────────────────────────────────────────────────────┐
│                  Lookup Server (Port 9999)                       │
│  - Manages question database                                     │
│  - Provides question retrieval API                               │
│  - Handles caching and indexing                                  │
└──────────────────────────────────────────────────────────────────┘
                              ↑
                              │ Socket/HTTP
                              │ Communication
                              ↓
┌──────────────────────────────────────────────────────────────────┐
│                  Game Server (Port 55555)                        │
├──────────────────────────────────────────────────────────────────┤
│                                                                   │
│  GameServer.initializeServices()                                │
│  ├─ UserRepository (data/users.json)                            │
│  ├─ AuthService                                                 │
│  ├─ RemoteQuestionRepository                                    │
│  │  └─ LookupServerClient (connects to Lookup Server)           │
│  ├─ GameManager                                                 │
│  └─ ScoreRepository (data/scores.json)                          │
│                                                                   │
│  ClientHandler (per connection)                                 │
│  └─ Uses GameManager → Uses RemoteQuestionRepository            │
│                                                                   │
└──────────────────────────────────────────────────────────────────┘
```

---

## Why Current Implementation Doesn't Have It

1. **MVP Approach** - Simplified for faster development
2. **No Network Overhead** - Questions loaded once at startup
3. **Easier Testing** - No external service dependencies
4. **Sufficient for Current Scale** - 10 questions in memory is fast
5. **Can Be Added Later** - Architecture supports it via interface

---

## To Implement Lookup Server Communication

1. Create `LookupServerClient` class
2. Create `RemoteQuestionRepository` class
3. Update `GameServer.initializeServices()` to use remote repository
4. Create actual Lookup Server (separate application)
5. Update tests to mock the lookup server

---

## Summary

**Current State:**
- ✓ Questions loaded from local JSON file
- ✓ No external lookup server
- ✓ Fast and simple
- ✓ Suitable for MVP

**If You Want Lookup Server:**
- Create LookupServerClient in GameServer.initializeServices()
- Implement RemoteQuestionRepository
- Create separate Lookup Server application
- Update communication protocol (HTTP or Socket)

**The code location where it would go:**
```
src/main/java/org/game/server/GameServer.java
Line 35: questionRepository = new QuestionRepository(...)
```

This is where you would replace local loading with remote lookup server communication.
