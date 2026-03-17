# Requirements Document: User Management & Persistence

## Introduction

The User Management system is the foundational layer of the Multiplayer Trivia System. It provides persistent storage and retrieval of user accounts with role-based access control (Admin/Player). This system enables user registration, credential storage, and role management necessary for authentication and authorization throughout the application.

## Glossary

- **User**: An entity representing a player or administrator in the system
- **Username**: Unique identifier for a user (Primary Key)
- **Password**: Credential used for authentication (stored securely)
- **Name**: Display name of the user
- **Role**: User classification - either "Admin" or "Player"
- **User_Repository**: Service responsible for persisting and retrieving user data
- **users.json**: JSON file storing all user records in the data folder
- **Persistence_Layer**: Component handling file I/O operations for user data

## Requirements

### Requirement 1: User Data Model

**User Story:** As a system architect, I want a well-defined user data model, so that user information is consistently structured and validated.

#### Acceptance Criteria

1. THE User_Model SHALL contain fields: username, password, name, and role
2. THE User_Model SHALL enforce username as a unique identifier (Primary Key)
3. THE User_Model SHALL restrict role to exactly two values: "Admin" or "Player"
4. THE User_Model SHALL validate that username is non-empty and contains only alphanumeric characters and underscores
5. THE User_Model SHALL validate that password is non-empty and at least 6 characters long
6. THE User_Model SHALL validate that name is non-empty and at most 100 characters

### Requirement 2: User Registration

**User Story:** As a new user, I want to register with a username, password, and name, so that I can create an account in the system.

#### Acceptance Criteria

1. WHEN a registration request is received with valid username, password, and name, THE User_Repository SHALL create a new user with role "Player" and persist it to users.json
2. WHEN a registration request is received with a username that already exists, THE User_Repository SHALL reject the registration and return a conflict error
3. WHEN a registration request is received with invalid username format, THE User_Repository SHALL reject the registration and return a validation error
4. WHEN a registration request is received with invalid password (less than 6 characters), THE User_Repository SHALL reject the registration and return a validation error
5. WHEN a registration request is received with empty name, THE User_Repository SHALL reject the registration and return a validation error
6. WHEN a user is successfully registered, THE User_Repository SHALL persist the new user to users.json immediately

### Requirement 3: User Retrieval

**User Story:** As an authentication service, I want to retrieve user credentials by username, so that I can verify login attempts.

#### Acceptance Criteria

1. WHEN a username is provided, THE User_Repository SHALL retrieve the corresponding user from users.json if it exists
2. WHEN a username is provided that does not exist, THE User_Repository SHALL return null or indicate user not found
3. WHEN retrieving a user, THE User_Repository SHALL return all user fields: username, password, name, and role
4. THE User_Repository SHALL support retrieving all users for administrative purposes

### Requirement 4: User Data Persistence

**User Story:** As a system operator, I want user data to persist across server restarts, so that user accounts are not lost.

#### Acceptance Criteria

1. WHEN users are registered or modified, THE User_Repository SHALL write all user data to users.json in valid JSON format
2. WHEN the server starts, THE User_Repository SHALL load all users from users.json into memory
3. WHEN users.json is corrupted or missing, THE User_Repository SHALL handle the error gracefully and initialize with an empty user list
4. WHEN multiple users are stored, THE User_Repository SHALL maintain data integrity with no data loss or duplication
5. THE User_Repository SHALL serialize user objects to JSON format with all required fields

### Requirement 5: Role-Based User Classification

**User Story:** As an administrator, I want users to have role-based classifications, so that I can distinguish between regular players and administrators.

#### Acceptance Criteria

1. WHEN a user is registered through normal registration, THE User_Repository SHALL assign the role "Player" by default
2. WHEN an administrator needs to be created, THE User_Repository SHALL support setting role to "Admin" (through administrative operations)
3. WHEN retrieving user information, THE User_Repository SHALL include the role field for authorization checks
4. THE User_Model SHALL prevent role values other than "Admin" or "Player"

### Requirement 6: User Data Validation

**User Story:** As a system architect, I want comprehensive input validation, so that invalid data cannot enter the system.

#### Acceptance Criteria

1. WHEN a user is created with invalid username (empty, special characters, or exceeds 50 characters), THE User_Model SHALL reject it with a validation error
2. WHEN a user is created with invalid password (empty or less than 6 characters), THE User_Model SHALL reject it with a validation error
3. WHEN a user is created with invalid name (empty or exceeds 100 characters), THE User_Model SHALL reject it with a validation error
4. WHEN a user is created with invalid role (not "Admin" or "Player"), THE User_Model SHALL reject it with a validation error
5. THE User_Model SHALL provide clear error messages indicating which field failed validation

