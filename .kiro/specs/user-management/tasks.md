# Implementation Plan: User Management & Persistence

## Overview

This implementation plan breaks down the User Management system into discrete coding tasks. The approach follows a bottom-up strategy: first implement the User model with validation, then the persistence layer, and finally integrate with the rest of the system. Each task builds on previous work with no orphaned code.

## Tasks

- [ ] 1. Set up project structure and core exceptions
  - Create custom exception classes: `UserAlreadyExistsException`, `ValidationException`, `UserNotFoundException`
  - Create package structure: `org.game.user.model`, `org.game.user.repository`, `org.game.user.exception`
  - _Requirements: 1.1, 2.2, 3.2, 6.1_

- [ ] 2. Implement User Model with validation
  - [ ] 2.1 Create User class with fields: username, password, name, role
    - Implement constructor with all fields
    - Implement getters for all fields
    - _Requirements: 1.1, 1.2, 1.3, 1.4, 1.5, 1.6_

  - [ ] 2.2 Implement validation logic in User class
    - Implement `isValid(): boolean` method
    - Implement `getValidationErrors(): List<String>` method
    - Validate username: alphanumeric + underscore, 1-50 characters
    - Validate password: minimum 6 characters
    - Validate name: 1-100 characters
    - Validate role: "Admin" or "Player" only
    - _Requirements: 1.4, 1.5, 1.6, 6.1, 6.2, 6.3, 6.4_

  - [ ]* 2.3 Write property test for User Model validation
    - **Property 3: Username Validation Enforcement**
    - **Property 4: Password Validation Enforcement**
    - **Property 5: Name Validation Enforcement**
    - **Property 10: Role Restriction**
    - **Validates: Requirements 6.1, 6.2, 6.3, 6.4**

  - [ ]* 2.4 Write unit tests for User Model
    - Test valid user creation
    - Test invalid username formats (empty, special chars, too long)
    - Test invalid password lengths
    - Test invalid name lengths
    - Test invalid roles
    - _Requirements: 1.4, 1.5, 1.6_

- [ ] 3. Implement User Repository with file persistence
  - [ ] 3.1 Create UserRepository class with in-memory cache
    - Implement `users: Map<String, User>` field
    - Implement constructor that loads from file
    - Implement `loadFromFile()` method to read users.json
    - Handle missing or corrupted files gracefully
    - _Requirements: 3.1, 3.2, 4.2, 4.3_

  - [ ] 3.2 Implement user registration in UserRepository
    - Implement `registerUser(username, password, name): User` method
    - Validate all inputs using User model
    - Check for duplicate username
    - Assign role "Player" by default
    - Persist to file immediately
    - Throw appropriate exceptions
    - _Requirements: 2.1, 2.2, 2.3, 2.4, 2.5, 2.6, 5.1_

  - [ ] 3.3 Implement user retrieval in UserRepository
    - Implement `getUserByUsername(username): User` method
    - Implement `getAllUsers(): List<User>` method
    - Implement `userExists(username): boolean` method
    - Return null for non-existent users
    - _Requirements: 3.1, 3.2, 3.3, 3.4_

  - [ ] 3.4 Implement file persistence in UserRepository
    - Implement `saveToFile()` method using Gson
    - Serialize users to JSON format with all fields
    - Create users.json if it doesn't exist
    - Handle file I/O errors gracefully
    - _Requirements: 4.1, 4.5_

  - [ ]* 3.5 Write property test for User Registration
    - **Property 1: User Registration Creates Persistent Record**
    - **Property 2: Duplicate Username Prevention**
    - **Property 6: Role Assignment on Registration**
    - **Validates: Requirements 2.1, 2.2, 2.6, 5.1**

  - [ ]* 3.6 Write property test for User Persistence
    - **Property 7: User Persistence Round Trip**
    - **Property 8: File Corruption Resilience**
    - **Property 9: Data Integrity with Multiple Users**
    - **Validates: Requirements 4.1, 4.2, 4.3, 4.4, 4.5**

  - [ ]* 3.7 Write unit tests for UserRepository
    - Test successful registration
    - Test duplicate username rejection
    - Test invalid input rejection
    - Test user retrieval by username
    - Test retrieve all users
    - Test file loading and saving
    - Test missing file handling
    - Test corrupted JSON handling
    - _Requirements: 2.1, 2.2, 3.1, 3.2, 4.1, 4.2, 4.3_

- [ ] 4. Checkpoint - Ensure all tests pass
  - Run all unit tests for User model and repository
  - Run all property-based tests
  - Verify users.json is created and populated correctly
  - Ensure all validation rules are enforced
  - Ask the user if questions arise

- [ ] 5. Create sample data and configuration
  - [ ] 5.1 Create initial users.json with sample users
    - Add one admin user for testing
    - Add one player user for testing
    - Ensure valid JSON format
    - _Requirements: 4.1, 4.5_

  - [ ] 5.2 Create data folder structure
    - Ensure data/ folder exists at project root
    - Verify users.json is in data/ folder
    - _Requirements: 4.1_

- [ ] 6. Integration with GameServer
  - [ ] 6.1 Add UserRepository instance to GameServer
    - Initialize UserRepository in GameServer constructor
    - Load users on server startup
    - Make repository accessible to ClientHandler
    - _Requirements: 3.1, 3.2, 3.3_

  - [ ] 6.2 Wire UserRepository to ClientHandler
    - Pass UserRepository reference to ClientHandler
    - Enable ClientHandler to verify credentials
    - _Requirements: 3.1, 3.2_

- [ ] 7. Final checkpoint - Ensure all tests pass
  - Run all unit tests
  - Run all property-based tests
  - Verify integration with GameServer
  - Ensure users.json persists correctly across server restarts
  - Ask the user if questions arise

## Notes

- Tasks marked with `*` are optional and can be skipped for faster MVP
- Each task references specific requirements for traceability
- Checkpoints ensure incremental validation
- Property tests validate universal correctness properties
- Unit tests validate specific examples and edge cases
- All code should follow Java conventions and be well-documented

