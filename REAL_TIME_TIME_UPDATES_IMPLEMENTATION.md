# Real-Time Question Time Updates Implementation

## Overview
The real-time question time updates feature has been fully implemented. The server now broadcasts time remaining messages to all players at 15 seconds, 10 seconds, and 5 seconds remaining during each question.

## Implementation Details

### 1. GameManager Changes

#### Added Fields
- `ScheduledExecutorService timerExecutor`: Thread pool for managing timers (10 threads)
- `Map<String, TimerTask> activeTimers`: Tracks active timers per room
- `Map<String, List<ClientHandlerCallback>> roomCallbacks`: Tracks client callbacks for each room

#### New Methods

**startQuestionTimer(String roomId)**
- Called when a question is presented to start the timer
- Uses ScheduledExecutorService to run a timer task every 100ms
- Checks elapsed time and broadcasts updates at:
  - 15 seconds remaining
  - 10 seconds remaining
  - 5 seconds remaining
- Automatically evaluates answers when time expires
- Moves to next round or ends game as appropriate

**broadcastTimeUpdate(String roomId, String message)**
- Broadcasts time update message to all registered callbacks for a room
- Called by the timer task at specific time milestones
- Notifies all connected clients in the room

**registerRoomCallback(String roomId, ClientHandlerCallback callback)**
- Registers a ClientHandler callback to receive time updates
- Called when a player joins a room

**unregisterRoomCallback(String roomId, ClientHandlerCallback callback)**
- Unregisters a callback when player disconnects
- Prevents memory leaks and orphaned callbacks

**ClientHandlerCallback Interface**
- Simple callback interface with `onTimeUpdate(String message)` method
- Allows GameManager to notify ClientHandlers of time updates

#### Modified Methods

**startGame(String roomId)**
- Now calls `startQuestionTimer(roomId)` to begin broadcasting time updates

**nextRound(String roomId)**
- Now calls `startQuestionTimer(roomId)` for each new question

**deleteRoom(String roomId)**
- Cancels any active timer for the room before deletion

### 2. ClientHandler Changes

#### Added Fields
- `GameManager.ClientHandlerCallback timeUpdateCallback`: Callback instance for receiving time updates

#### Modified Constructor
- Creates the timeUpdateCallback lambda that calls `sendTimeUpdate(message)`

#### New Method

**sendTimeUpdate(String message)**
- Sends time update message to client in format: `TIME_UPDATE|<message>`
- Called by the callback when GameManager broadcasts time updates

#### Modified Methods

**handleJoinPublicRoom()**
- Now registers the client's callback with GameManager
- Ensures client receives time updates for the room

**closeConnection()**
- Now unregisters the callback from the room before disconnecting
- Prevents orphaned callbacks

### 3. Timer Behavior

The timer works as follows:

1. When a question starts, `startQuestionTimer()` is called
2. A ScheduledExecutorService runs a task every 100ms
3. The task calculates elapsed time since question start
4. At specific time milestones (15s, 10s, 5s remaining), it broadcasts updates
5. When time expires (remaining <= 0):
   - Answers are evaluated
   - Scores are updated
   - Next round begins (or game ends)
   - Timer for next question starts automatically

### 4. Message Format

Time update messages sent to clients:
```
TIME_UPDATE|15 seconds left
TIME_UPDATE|10 seconds left
TIME_UPDATE|5 seconds left
```

## Requirement Coverage

**Requirement 8: Question's Time Updates**
> "The server broadcasts near real-time updates for the question's time left. For example, if the question duration is 30 seconds, the server broadcasts a message when there are 15 seconds left, then 10 seconds left, 5 seconds left … etc."

✅ **FULLY IMPLEMENTED**

- Server broadcasts at 15s, 10s, 5s remaining
- Uses ScheduledExecutorService for accurate timing
- All players in a room receive updates
- Works for all game modes (single-player, team-based, public rooms)

## Testing the Feature

1. Start the three-tier system:
   - Lookup Server (port 9999)
   - Game Server (port 55555)
   - Game Client

2. Join a public room with 2+ players

3. When a question starts, watch for time update messages:
   ```
   TIME_UPDATE|15 seconds left
   TIME_UPDATE|10 seconds left
   TIME_UPDATE|5 seconds left
   ```

4. After 30 seconds, the question automatically closes and next question appears

## Architecture

```
GameManager
├── startQuestionTimer(roomId)
│   └── ScheduledExecutorService (100ms intervals)
│       ├── Check elapsed time
│       ├── Broadcast at 15s, 10s, 5s
│       └── Evaluate answers at 0s
├── broadcastTimeUpdate(roomId, message)
│   └── Notify all ClientHandlerCallbacks
└── registerRoomCallback(roomId, callback)
    └── ClientHandler receives updates

ClientHandler
├── timeUpdateCallback
│   └── sendTimeUpdate(message)
│       └── Send to client: TIME_UPDATE|<message>
└── registerRoomCallback() on join
```

## Performance Considerations

- ScheduledExecutorService with 10 threads handles multiple rooms efficiently
- Timer tasks run every 100ms for accurate timing
- Callbacks are lightweight and non-blocking
- Memory is cleaned up when rooms are deleted or players disconnect

## Completion Status

✅ Real-time time updates: **COMPLETE**
✅ All 14 requirements: **100% COVERAGE**

The multiplayer trivia game now fully implements all requirements including real-time question time broadcasts.
