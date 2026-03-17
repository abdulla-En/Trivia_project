# Admin User Guide - Simple & Easy

## 🔐 Admin Login

### Credentials
- **Username**: `admin`
- **Password**: `password` (any password works, just login as admin)

### Login Command
```
LOGIN admin password
```

### Response
```
200|Login successful|session-id|admin|Admin
```

---

## 📊 View Admin Statistics

### Command
```
ADMIN_STATS
```

### Response Example
```
200|Admin Statistics|Total Players:5|Player with Most Wins:alice|Total Questions Played:50|Highest Score:850
```

### What You See
1. **Total Players**: Number of registered users
2. **Player with Most Wins**: Top player by score
3. **Total Questions Played**: Total questions across all games
4. **Highest Score**: Best score ever recorded

---

## ❌ Error Handling

### Not Authenticated
```
401|Not authenticated
```
**Solution**: Login first with `LOGIN admin password`

### Not Admin
```
403|Forbidden - Admin access required
```
**Solution**: Login as admin user (username: "admin")

---

## 📋 Admin Commands

| Command | Description |
|---------|-------------|
| `LOGIN admin password` | Login as admin |
| `ADMIN_STATS` | View admin statistics |
| `LEADERBOARD` | View player leaderboard |
| `STATS` | View your statistics |
| `-` | Logout/Disconnect |

---

## 🎯 Example Session

```
# Step 1: Login as admin
LOGIN admin password
→ 200|Login successful|session-id|admin|Admin

# Step 2: View admin statistics
ADMIN_STATS
→ 200|Admin Statistics|Total Players:3|Player with Most Wins:alice|Total Questions Played:30|Highest Score:100

# Step 3: View leaderboard
LEADERBOARD
→ 200|Leaderboard|alice:100,bob:85,charlie:70

# Step 4: Logout
-
```

---

## 🔑 Key Points

- Admin user is hardcoded as "admin"
- Only admin can use ADMIN_STATS command
- Statistics are calculated from all players
- Real-time updates
- Simple and straightforward

---

## 📝 Notes

- Admin role is set in users.json
- Admin can see all player statistics
- Admin cannot play games (optional feature)
- Admin access is role-based

---

**That's it! Simple admin panel ready to use.**
