# Implementation Plan: Authentication Service

## Overview

This implementation plan breaks down the Authentication Service into discrete coding tasks. The approach builds on the User Management system: first implement password hashing, then session management, then the authentication service itself, and finally integrate with ClientHandler. Each task builds on previous work with no orphaned code.

## Tasks

- [ ] 1. Set up authentication project structure and dependencies
  - Add bcrypt dependency to pom.xml: `org.mindrot:jbcrypt:0.4`
  - Create package structure: `org.game.auth.service`, `org.game.auth.session`, `org.game.auth.response`
  - Create custom exception classes: `AuthenticationException`, `SessionException`
  - _Requirements: 5.2, 5.3_

- [ ] 2. Implement Password Hasher with bcrypt
  - [ ] 2.1 Create PasswordHasher class
    - Implement `hashPassword(password): String` using bcrypt with 12 rounds
    - Implement `verifyPassword(password, hash): boolean` for secure comparison
    - Implement `isValidPassword(password): boolean` to check minimum 6 characters
    - _Requirements: 5.2, 5.3, 5.4_

  - [ ]* 2.2 Write property test for Password Hashing
    - **Property 14: Password Hash Verification**
    - **Property 15: Wrong Password Fails Verification**
    - **Validates: Requirements 5.2, 5.3**

  - [ ]* 2.3 Write unit tests for PasswordHasher
    - Test valid password hashing
    - Test correct password verification
    - Test incorrect password rejection
    - Test password validation rules
    - _Requirements: 5.2, 5.3, 5.4_

- [ ] 3. Implement Session Management
  - [ ] 3.1 Create Session class
    - Implement fields: sessionId, username, role, createdAt, lastActivity
    - Implement getters for all fields
    - _Requirements: 3.1, 3.2_

  - [ ] 3.2 Create SessionManager class
    - Implement `createSession(username, role): String` to generate unique sessionId
    - Implement `getSession(sessionId): Session` to retrieve session
    - Implement `isSessionValid(sessionId): boolean` to check session existence
    - Implement `getUserFromSession(sessionId): String` to get username
    - Implement `getRoleFromSession(sessionId): String` to get role
    - Implement `terminateSession(sessionId): void` to end session
    - Implement `terminateUserSessions(username): void` to end all user sessions
    - Use thread-safe Map (ConcurrentHashMap) for concurrent access
    - _Requirements: 3.1, 3.2, 3.5, 7.1, 7.2, 7.3, 7.4_

  - [ ]* 3.3 Write property test for Session Management
    - **Property 9: Session Persists After Login**
    - **Property 10: Unauthenticated Access Denied**
    - **Property 13: Session Termination Invalidates Access**
    - **Property 16: Concurrent Sessions Independent**
    - **Validates: Requirements 3.1, 3.2, 3.5, 7.2, 7.3**

  - [ ]* 3.4 Write unit tests for SessionManager
    - Test session creation
    - Test session retrieval
    - Test session validity check
    - Test session termination
    - Test multiple concurrent sessions
    - _Requirements: 3.1, 3.2, 3.5_

- [ ] 4. Implement Authentication Response Handler
  - [ ] 4.1 Create AuthResponse class
    - Implement fields: statusCode, message, sessionId, username, role, errorDetails
    - Implement getters for all fields
    - _Requirements: 1.1, 1.2, 1.3, 2.1, 2.2_

  - [ ] 4.2 Create AuthResponseHandler class
    - Implement `successLogin(username, role, sessionId): AuthResponse`
    - Implement `successRegister(username): AuthResponse`
    - Implement `errorUserNotFound(): AuthResponse` (404)
    - Implement `errorInvalidCredentials(): AuthResponse` (401)
    - Implement `errorUserExists(): AuthResponse` (409)
    - Implement `errorValidation(field, reason): AuthResponse` (400)
    - Implement `errorUnauthorized(): AuthResponse` (403)
    - Implement `errorServerError(reason): AuthResponse` (500)
    - _Requirements: 6.1, 6.2, 6.3, 6.4_

  - [ ]* 4.3 Write unit tests for AuthResponseHandler
    - Test all response types return correct status codes
    - Test response messages are descriptive
    - Test optional fields are populated correctly
    - _Requirements: 6.1, 6.2, 6.3_

- [ ] 5. Implement Authentication Service
  - [ ] 5.1 Create AuthService class
    - Implement constructor: `AuthService(userRepository)`
    - Initialize SessionManager and PasswordHasher
    - _Requirements: 1.1, 2.1_

  - [ ] 5.2 Implement login method in AuthService
    - Implement `login(username, password): AuthResponse`
    - Validate username and password are not empty
    - Retrieve user from UserRepository
    - Verify password using PasswordHasher
    - Create session using SessionManager
    - Return appropriate response (200, 401, 404)
    - _Requirements: 1.1, 1.2, 1.3, 1.4, 1.5, 1.6_

  - [ ] 5.3 Implement registration method in AuthService
    - Implement `register(name, username, password): AuthResponse`
    - Validate all inputs (username, password, name)
    - Delegate to UserRepository.registerUser()
    - Handle duplicate username (409)
    - Handle validation errors (400)
    - Return 201 on success
    - _Requirements: 2.1, 2.2, 2.3, 2.4, 2.5, 2.6_

  - [ ] 5.4 Implement session verification methods in AuthService
    - Implement `isAuthenticated(sessionId): boolean`
    - Implement `getUserRole(sessionId): String`
    - Implement `isAdmin(sessionId): boolean`
    - Implement `logout(sessionId): void`
    - _Requirements: 3.3, 3.4, 4.1, 4.2, 4.3, 4.4, 4.5_

  - [ ] 5.5 Implement credential validation in AuthService
    - Implement `validateCredentials(username, password): boolean`
    - Used internally by login method
    - _Requirements: 1.1_

  - [ ]* 5.6 Write property test for Authentication Service
    - **Property 1: Valid Credentials Grant Access**
    - **Property 2: Invalid Credentials Deny Access**
    - **Property 3: Non-Existent User Returns 404**
    - **Property 4: Empty Credentials Denied**
    - **Property 5: Successful Login Returns Role**
    - **Property 6: Duplicate Username Registration Fails**
    - **Property 7: Valid Registration Creates Session**
    - **Property 8: Invalid Registration Rejected**
    - **Property 11: Admin Role Grants Access**
    - **Property 12: Player Role Denies Admin Access**
    - **Validates: Requirements 1.1, 1.2, 1.3, 1.4, 1.5, 1.6, 2.1, 2.2, 2.3, 2.4, 2.5, 2.6, 4.1, 4.2, 4.3, 4.4, 4.5**

  - [ ]* 5.7 Write unit tests for AuthService
    - Test successful login
    - Test login with invalid password
    - Test login with non-existent user
    - Test login with empty credentials
    - Test successful registration
    - Test registration with duplicate username
    - Test registration with invalid inputs
    - Test session verification
    - Test admin role check
    - Test logout
    - _Requirements: 1.1, 1.2, 1.3, 1.4, 1.5, 1.6, 2.1, 2.2, 2.3, 2.4, 2.5, 2.6, 3.3, 3.4, 4.1, 4.2, 4.3, 4.4, 4.5_

- [ ] 6. Checkpoint - Ensure all tests pass
  - Run all unit tests for PasswordHasher, SessionManager, and AuthService
  - Run all property-based tests
  - Verify authentication flows work correctly
  - Ensure concurrent authentication is thread-safe
  - Ask the user if questions arise

- [ ] 7. Integrate AuthService with ClientHandler
  - [ ] 7.1 Add AuthService instance to GameServer
    - Initialize AuthService in GameServer constructor
    - Pass AuthService reference to ClientHandler
    - _Requirements: 1.1, 2.1_

  - [ ] 7.2 Update ClientHandler to handle LOGIN command
    - Parse LOGIN command: "LOGIN <username> <password>"
    - Call AuthService.login()
    - Send response with status code and sessionId
    - Store sessionId in ClientHandler for future commands
    - _Requirements: 1.1, 1.2, 1.3, 1.4, 1.5, 1.6_

  - [ ] 7.3 Update ClientHandler to handle REGISTER command
    - Parse REGISTER command: "REGISTER <name> <username> <password>"
    - Call AuthService.register()
    - Send response with status code
    - _Requirements: 2.1, 2.2, 2.3, 2.4, 2.5, 2.6_

  - [ ] 7.4 Add authentication gate to ClientHandler
    - Before processing any game command (JOIN, ANSWER, etc.), verify session is authenticated
    - Reject unauthenticated commands with 401 response
    - _Requirements: 3.3, 3.4_

  - [ ] 7.5 Add role-based access control to ClientHandler
    - For admin-only operations, check if user has Admin role
    - Reject non-admin users with 403 response
    - _Requirements: 4.1, 4.2, 4.3, 4.4, 4.5_

  - [ ]* 7.6 Write integration tests for ClientHandler authentication
    - Test LOGIN command flow
    - Test REGISTER command flow
    - Test authentication gate for game commands
    - Test role-based access control
    - _Requirements: 1.1, 2.1, 3.3, 3.4, 4.1, 4.2, 4.3, 4.4, 4.5_

- [ ] 8. Final checkpoint - Ensure all tests pass
  - Run all unit tests
  - Run all property-based tests
  - Run integration tests
  - Verify authentication flows work end-to-end
  - Ensure concurrent authentication is thread-safe
  - Ask the user if questions arise

## Notes

- Tasks marked with `*` are optional and can be skipped for faster MVP
- Each task references specific requirements for traceability
- Checkpoints ensure incremental validation
- Property tests validate universal correctness properties
- Unit tests validate specific examples and edge cases
- All code should follow Java conventions and be well-documented
- Use ConcurrentHashMap for thread-safe session storage

