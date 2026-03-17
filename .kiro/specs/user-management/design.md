# Design Document: User Management & Persistence

## Overview

The User Management system provides a persistent layer for storing and retrieving user accounts. It implements a file-based JSON storage mechanism with in-memory caching for performance. The system validates all user data according to business rules and maintains data integrity across server restarts.

## Architecture

```
┌─────────────────────────────────────────────────────────┐
│                  User Management Layer                   │
├─────────────────────────────────────────────────────────┤
│                                                           │
│  ┌──────────────────┐         ┌──────────────────┐      │
│  │  User_Model      │         │ User_Repository  │      │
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
│                            │  users.json      │          │
│                            │  (File Storage)  │          │
│                            └──────────────────┘          │
│                                                           │
└─────────────────────────────────────────────────────────┘
```

## Components and Interfaces

### Component 1: User Model

**Responsibility**: Represent a user entity with validation logic

**Class**: `User`

**Fields**:
- `username: String` - Unique identifier, alphanumeric + underscore, 1-50 chars
- `password: String` - Minimum 6 characters
- `name: String` - Display name, 1-100 characters
- `role: String` - Either "Admin" or "Player"

**Methods**:
- `User(username, password, name, role)` - Constructor with validation
- `isValid(): boolean` - Validates all fields according to business rules
- `getValidationErrors(): List<String>` - Returns list of validation errors
- `getUsername(): String`
- `getPassword(): String`
- `getName(): String`
- `getRole(): String`

**Validation Rules**:
- Username: non-empty, alphanumeric + underscore only, 1-50 characters
- Password: non-empty, minimum 6 characters
- Name: non-empty, maximum 100 characters
- Role: must be "Admin" or "Player"

### Component 2: User Repository

**Responsibility**: Manage persistence and retrieval of users

**Class**: `UserRepository`

**Fields**:
- `users: Map<String, User>` - In-memory cache of users (username → User)
- `filePath: String` - Path to users.json file
- `gson: Gson` - JSON serializer/deserializer

**Methods**:
- `UserRepository(filePath)` - Constructor, loads users from file
- `registerUser(username, password, name): User` - Creates and persists new user
- `getUserByUsername(username): User` - Retrieves user by username
- `getAllUsers(): List<User>` - Returns all users
- `userExists(username): boolean` - Checks if user exists
- `saveToFile(): void` - Persists all users to users.json
- `loadFromFile(): void` - Loads users from users.json
- `handleFileError(): void` - Gracefully handles file I/O errors

**Error Handling**:
- Duplicate username → throws `UserAlreadyExistsException`
- Invalid user data → throws `ValidationException`
- File I/O errors → logs error, initializes empty user list
- Corrupted JSON → logs error, initializes empty user list

### Component 3: JSON Serializer

**Responsibility**: Convert User objects to/from JSON format

**Implementation**: Uses Gson library (already in pom.xml)

**JSON Format**:
```json
{
  "users": [
    {
      "username": "john_doe",
      "password": "hashed_password",
      "name": "John Doe",
      "role": "Player"
    },
    {
      "username": "admin_user",
      "password": "hashed_password",
      "name": "Admin User",
      "role": "Admin"
    }
  ]
}
```

## Data Models

### User Entity

```
User {
  username: String (PK, unique, alphanumeric + underscore, 1-50 chars)
  password: String (min 6 chars)
  name: String (1-100 chars)
  role: String (enum: "Admin" | "Player")
}
```

### Storage Format (users.json)

```json
{
  "users": [
    {
      "username": "string",
      "password": "string",
      "name": "string",
      "role": "Admin|Player"
    }
  ]
}
```

## Correctness Properties

A property is a characteristic or behavior that should hold true across all valid executions of a system—essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.

### Property 1: User Registration Creates Persistent Record

**For any** valid user registration request with unique username, password, and name, after registration completes, retrieving that user by username should return the exact same user data.

**Validates: Requirements 2.1, 2.6, 3.1, 4.1**

### Property 2: Duplicate Username Prevention

**For any** user already registered with username U, attempting to register another user with the same username U should fail with a conflict error, and the original user should remain unchanged.

**Validates: Requirements 2.2**

### Property 3: Username Validation Enforcement

**For any** invalid username (empty, contains special characters, or exceeds 50 characters), attempting to register with that username should fail with a validation error, and no user should be created.

**Validates: Requirements 2.3, 6.1**

### Property 4: Password Validation Enforcement

**For any** invalid password (empty or less than 6 characters), attempting to register with that password should fail with a validation error, and no user should be created.

**Validates: Requirements 2.4, 6.2**

### Property 5: Name Validation Enforcement

**For any** invalid name (empty or exceeds 100 characters), attempting to register with that name should fail with a validation error, and no user should be created.

**Validates: Requirements 2.5, 6.3**

### Property 6: Role Assignment on Registration

**For any** user registered through the standard registration process, the assigned role should be exactly "Player", not "Admin".

**Validates: Requirements 5.1**

### Property 7: User Persistence Round Trip

**For any** set of users persisted to users.json, loading from the file should produce an equivalent set of users with all fields intact (username, password, name, role).

**Validates: Requirements 4.1, 4.2, 4.5**

### Property 8: File Corruption Resilience

**When** users.json is missing, corrupted, or unreadable, the system should initialize with an empty user list and continue operating without crashing.

**Validates: Requirements 4.3**

### Property 9: Data Integrity with Multiple Users

**For any** sequence of user registrations, the final persisted state should contain exactly those users with no data loss or duplication.

**Validates: Requirements 4.4**

### Property 10: Role Restriction

**For any** user in the system, the role field must be exactly "Admin" or "Player", never any other value.

**Validates: Requirements 5.4, 6.4**

## Error Handling

**Registration Errors**:
- `UserAlreadyExistsException` - Username already registered
- `ValidationException` - Invalid username, password, or name format
- `IOException` - File I/O errors during persistence

**Retrieval Errors**:
- `UserNotFoundException` - User does not exist (return null or empty Optional)
- `IOException` - File I/O errors during load

**File Errors**:
- Missing users.json → Initialize empty user list, create file on first save
- Corrupted JSON → Log error, initialize empty user list
- Permission denied → Log error, attempt to continue with in-memory cache

**Error Messages**:
- "Username already exists"
- "Username must be alphanumeric with underscores, 1-50 characters"
- "Password must be at least 6 characters"
- "Name must be 1-100 characters"
- "Role must be 'Admin' or 'Player'"
- "Failed to load users from file: [reason]"
- "Failed to save users to file: [reason]"

## Testing Strategy

### Unit Tests

Unit tests verify specific examples and edge cases:

1. **User Model Validation**
   - Valid user creation succeeds
   - Invalid username formats are rejected
   - Invalid password lengths are rejected
   - Invalid name lengths are rejected
   - Invalid roles are rejected

2. **User Registration**
   - Successful registration with valid data
   - Duplicate username rejection
   - Invalid input rejection
   - Default role assignment to "Player"

3. **User Retrieval**
   - Retrieve existing user returns correct data
   - Retrieve non-existent user returns null
   - Retrieve all users returns complete list

4. **File Persistence**
   - Users are saved to users.json in correct format
   - Users are loaded from users.json correctly
   - Missing file is handled gracefully
   - Corrupted JSON is handled gracefully

### Property-Based Tests

Property-based tests verify universal properties across many generated inputs using a PBT library (e.g., QuickCheck for Java, or similar).

**Configuration**:
- Minimum 100 iterations per property test
- Generate random valid usernames, passwords, names
- Generate edge cases: empty strings, boundary lengths, special characters
- Each test tagged with property number and requirements reference

**Test Tags Format**:
```
Feature: user-management, Property 1: User Registration Creates Persistent Record
Feature: user-management, Property 2: Duplicate Username Prevention
Feature: user-management, Property 3: Username Validation Enforcement
Feature: user-management, Property 4: Password Validation Enforcement
Feature: user-management, Property 5: Name Validation Enforcement
Feature: user-management, Property 6: Role Assignment on Registration
Feature: user-management, Property 7: User Persistence Round Trip
Feature: user-management, Property 8: File Corruption Resilience
Feature: user-management, Property 9: Data Integrity with Multiple Users
Feature: user-management, Property 10: Role Restriction
```

**Property Test Library**: Use a Java property-based testing framework such as:
- QuickCheck (via jqwik or similar)
- Hypothesis (if using Python bindings)
- Or equivalent framework for Java

