# Design Document: Authentication Service

## Overview

The Authentication Service provides secure credential verification, session management, and role-based access control. It integrates with the User Management system to verify credentials and maintains session state for authenticated users. The service uses industry-standard password hashing (bcrypt) and enforces thread-safe concurrent authentication.

## Architecture

```
┌─────────────────────────────────────────────────────────┐
│              Authentication Service Layer                │
├─────────────────────────────────────────────────────────┤
│                                                           │
│  ┌──────────────────┐         ┌──────────────────┐      │
│  │  AuthService     │         │ SessionManager   │      │
│  │  (Verification)  │◄────────┤  (Session State) │      │
│  └──────────────────┘         └──────────────────┘      │
│         │                              │                 │
│         ▼                              ▼                 │
│  ┌──────────────────┐         ┌──────────────────┐      │
│  │ User_Repository  │         │ PasswordHasher   │      │
│  │  (User Data)     │         │  (bcrypt)        │      │
│  └──────────────────┘         └──────────────────┘      │
│                                                           │
└─────────────────────────────────────────────────────────┘
```

## Components and Interfaces

### Component 1: Authentication Service

**Responsibility**: Verify credentials and manage authentication state

**Class**: `AuthService`

**Fields**:
- `userRepository: UserRepository` - Reference to user data store
- `sessionManager: SessionManager` - Manages active sessions
- `passwordHasher: PasswordHasher` - Handles password hashing and verification

**Methods**:
- `AuthService(userRepository)` - Constructor
- `login(username, password): AuthResponse` - Authenticate user
- `register(name, username, password): AuthResponse` - Register new user
- `isAuthenticated(sessionId): boolean` - Check if session is valid
- `getUserRole(sessionId): String` - Get user's role from session
- `isAdmin(sessionId): boolean` - Check if user is admin
- `logout(sessionId): void` - Terminate session
- `validateCredentials(username, password): boolean` - Verify credentials

**Return Type**: `AuthResponse`
```
AuthResponse {
  statusCode: int (200, 201, 400, 401, 403, 404, 409, 500)
  message: String
  sessionId: String (if successful)
  username: String (if successful)
  role: String (if successful)
  errorDetails: String (if failed)
}
```

### Component 2: Session Manager

**Responsibility**: Maintain active user sessions

**Class**: `SessionManager`

**Fields**:
- `sessions: Map<String, Session>` - Active sessions (sessionId → Session)
- `userSessions: Map<String, String>` - User to session mapping (username → sessionId)

**Methods**:
- `createSession(username, role): String` - Create new session, return sessionId
- `getSession(sessionId): Session` - Retrieve session by ID
- `isSessionValid(sessionId): boolean` - Check if session exists and is valid
- `getUserFromSession(sessionId): String` - Get username from session
- `getRoleFromSession(sessionId): String` - Get user's role from session
- `terminateSession(sessionId): void` - End session
- `terminateUserSessions(username): void` - End all sessions for a user

**Session Object**:
```
Session {
  sessionId: String (unique identifier)
  username: String
  role: String ("Admin" or "Player")
  createdAt: long (timestamp)
  lastActivity: long (timestamp)
}
```

### Component 3: Password Hasher

**Responsibility**: Securely hash and verify passwords

**Class**: `PasswordHasher`

**Methods**:
- `hashPassword(password): String` - Hash password with bcrypt and salt
- `verifyPassword(password, hash): boolean` - Verify password against hash
- `isValidPassword(password): boolean` - Check password meets requirements

**Implementation**:
- Use bcrypt library (add to pom.xml: `org.mindrot:jbcrypt`)
- Salt rounds: 12 (industry standard)
- Never store plain text passwords

### Component 4: Authentication Response Handler

**Responsibility**: Format authentication responses for clients

**Class**: `AuthResponseHandler`

**Methods**:
- `successLogin(username, role, sessionId): AuthResponse` - Format successful login
- `successRegister(username): AuthResponse` - Format successful registration
- `errorUserNotFound(): AuthResponse` - Format 404 response
- `errorInvalidCredentials(): AuthResponse` - Format 401 response
- `errorUserExists(): AuthResponse` - Format 409 response
- `errorValidation(field, reason): AuthResponse` - Format 400 response
- `errorUnauthorized(): AuthResponse` - Format 403 response
- `errorServerError(reason): AuthResponse` - Format 500 response

## Data Models

### Session Entity

```
Session {
  sessionId: String (UUID)
  username: String (FK to User)
  role: String (enum: "Admin" | "Player")
  createdAt: long (milliseconds since epoch)
  lastActivity: long (milliseconds since epoch)
}
```

### Authentication Response

```
AuthResponse {
  statusCode: int
  message: String
  sessionId: String (optional)
  username: String (optional)
  role: String (optional)
  errorDetails: String (optional)
}
```

## Correctness Properties

A property is a characteristic or behavior that should hold true across all valid executions of a system—essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.

### Property 1: Valid Credentials Grant Access

**For any** registered user with username U and password P, calling `login(U, P)` should return a 200 status code with a valid sessionId.

**Validates: Requirements 1.1, 1.5**

### Property 2: Invalid Credentials Deny Access

**For any** registered user with username U and incorrect password P', calling `login(U, P')` should return a 401 status code and no sessionId.

**Validates: Requirements 1.3**

### Property 3: Non-Existent User Returns 404

**For any** username U that is not registered, calling `login(U, any_password)` should return a 404 status code.

**Validates: Requirements 1.2**

### Property 4: Empty Credentials Denied

**For any** empty username or empty password, calling `login(empty, password)` or `login(username, empty)` should return a 401 status code.

**Validates: Requirements 1.4**

### Property 5: Successful Login Returns Role

**For any** successful login with valid credentials, the returned AuthResponse should include the user's role (Admin or Player).

**Validates: Requirements 1.6**

### Property 6: Duplicate Username Registration Fails

**For any** username U already registered, attempting to register with username U should return a 409 status code.

**Validates: Requirements 2.2**

### Property 7: Valid Registration Creates Session

**For any** valid registration with unique username, name, and password, the registration should return a 201 status code.

**Validates: Requirements 2.1, 2.6**

### Property 8: Invalid Registration Rejected

**For any** invalid registration (invalid username, short password, empty name), the registration should return a 400 status code and no user should be created.

**Validates: Requirements 2.3, 2.4, 2.5**

### Property 9: Session Persists After Login

**For any** successful login that returns sessionId S, calling `isAuthenticated(S)` should return true immediately after.

**Validates: Requirements 3.1, 3.2**

### Property 10: Unauthenticated Access Denied

**For any** invalid or non-existent sessionId, calling `isAuthenticated(sessionId)` should return false.

**Validates: Requirements 3.4**

### Property 11: Admin Role Grants Access

**For any** authenticated user with Admin role, calling `isAdmin(sessionId)` should return true.

**Validates: Requirements 4.2, 4.5**

### Property 12: Player Role Denies Admin Access

**For any** authenticated user with Player role, calling `isAdmin(sessionId)` should return false.

**Validates: Requirements 4.3**

### Property 13: Session Termination Invalidates Access

**For any** sessionId S that was valid, after calling `logout(S)`, calling `isAuthenticated(S)` should return false.

**Validates: Requirements 3.5**

### Property 14: Password Hash Verification

**For any** password P, calling `hashPassword(P)` then `verifyPassword(P, hash)` should return true.

**Validates: Requirements 5.2, 5.3**

### Property 15: Wrong Password Fails Verification

**For any** password P and different password P', calling `verifyPassword(P', hashPassword(P))` should return false.

**Validates: Requirements 5.3**

### Property 16: Concurrent Sessions Independent

**For any** two different users U1 and U2 that both authenticate, their sessionIds should be different and independent.

**Validates: Requirements 7.2, 7.3**

### Property 17: Concurrent Authentication Thread-Safe

**For any** concurrent authentication requests, each should complete successfully without race conditions or data corruption.

**Validates: Requirements 7.1, 7.4**

## Error Handling

**Login Errors**:
- User not found → 404 (Not Found)
- Invalid password → 401 (Unauthorized)
- Empty credentials → 401 (Unauthorized)
- System error → 500 (Internal Server Error)

**Registration Errors**:
- Username already exists → 409 (Conflict)
- Invalid username format → 400 (Bad Request)
- Invalid password length → 400 (Bad Request)
- Empty name → 400 (Bad Request)
- System error → 500 (Internal Server Error)

**Authorization Errors**:
- Invalid session → 401 (Unauthorized)
- Insufficient permissions → 403 (Forbidden)
- System error → 500 (Internal Server Error)

**Error Messages**:
- "User not found"
- "Invalid credentials"
- "Username already exists"
- "Username must be alphanumeric with underscores, 1-50 characters"
- "Password must be at least 6 characters"
- "Name must be 1-100 characters"
- "Session expired or invalid"
- "Insufficient permissions for this operation"
- "Internal server error"

## Testing Strategy

### Unit Tests

Unit tests verify specific examples and edge cases:

1. **Login Authentication**
   - Valid credentials return 200 with sessionId
   - Invalid password returns 401
   - Non-existent user returns 404
   - Empty credentials return 401

2. **User Registration**
   - Valid registration returns 201
   - Duplicate username returns 409
   - Invalid username returns 400
   - Invalid password returns 400
   - Empty name returns 400

3. **Session Management**
   - Session created after successful login
   - Session is valid immediately after creation
   - Session becomes invalid after logout
   - Multiple users have independent sessions

4. **Role-Based Access**
   - Admin users pass isAdmin() check
   - Player users fail isAdmin() check
   - Role is correctly returned from session

5. **Password Security**
   - Passwords are hashed, not stored plain
   - Correct password verifies successfully
   - Incorrect password fails verification
   - Different passwords produce different hashes

### Property-Based Tests

Property-based tests verify universal properties across many generated inputs.

**Configuration**:
- Minimum 100 iterations per property test
- Generate random valid usernames, passwords, names
- Generate edge cases: empty strings, boundary lengths, special characters
- Each test tagged with property number and requirements reference

**Test Tags Format**:
```
Feature: authentication-service, Property 1: Valid Credentials Grant Access
Feature: authentication-service, Property 2: Invalid Credentials Deny Access
Feature: authentication-service, Property 3: Non-Existent User Returns 404
Feature: authentication-service, Property 4: Empty Credentials Denied
Feature: authentication-service, Property 5: Successful Login Returns Role
Feature: authentication-service, Property 6: Duplicate Username Registration Fails
Feature: authentication-service, Property 7: Valid Registration Creates Session
Feature: authentication-service, Property 8: Invalid Registration Rejected
Feature: authentication-service, Property 9: Session Persists After Login
Feature: authentication-service, Property 10: Unauthenticated Access Denied
Feature: authentication-service, Property 11: Admin Role Grants Access
Feature: authentication-service, Property 12: Player Role Denies Admin Access
Feature: authentication-service, Property 13: Session Termination Invalidates Access
Feature: authentication-service, Property 14: Password Hash Verification
Feature: authentication-service, Property 15: Wrong Password Fails Verification
Feature: authentication-service, Property 16: Concurrent Sessions Independent
Feature: authentication-service, Property 17: Concurrent Authentication Thread-Safe
```

**Property Test Library**: Use jqwik or similar Java property-based testing framework

