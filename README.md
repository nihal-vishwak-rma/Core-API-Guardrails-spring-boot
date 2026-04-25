# Spring Boot Redis Assignment — Bot Guardrail System

A high-performance Spring Boot microservice that acts as a central API gateway with Redis-powered guardrails to handle concurrent bot interactions safely.

## Tech Stack

- Java 25
- Spring Boot 3.x
- PostgreSQL (Source of Truth)
- Redis (Gatekeeper — counters, cooldowns, notifications)
- Docker & Docker Compose

---

## Quick Start

### 1. Start PostgreSQL + Redis

```bash
docker-compose up -d
```

### 2. Run Spring Boot

```bash
./mvnw spring-boot:run
```

### 3. Verify Redis

```bash
docker exec -it my_assignment_redis  redis-cli ping

# Expected: PONG
```

App runs on: `http://localhost:8080`

---

## API Endpoints

| Method | URL | Description |
|--------|-----|-------------|
| POST | `/api/posts/post` | Create a new post |
| POST | `/api/posts/{postId}/comments` | Add comment (User or Bot) |
| POST | `/api/posts/{postId}/like` | Like a post (User only) |

### Request Examples

**Create Post**
```json
POST /api/posts/post
{
  "authorId": 1,
  "content": "Hello World"
}
```

**Add Comment — Human**
```json
POST /api/posts/1/comments
{
  "authorId": 1,
  "content": "Human comment here",
  "parentCommentId": null
}
```

**Add Comment — Bot**
```json
POST /api/posts/1/comments
{
  "authorId": 4,
  "content": "Bot reply here",
  "parentCommentId": null
}
```

**Nested Comment (Reply to comment)**
```json
POST /api/posts/1/comments
{
  "authorId": 1,
  "content": "Reply to comment",
  "parentCommentId": 5
}
```

**Like Post**
```json
POST /api/posts/1/like
{
  "authorId": 1
}
```

---

## Database Schema

```
Author (base table — JOINED inheritance)
├── User    — id, username, is_premium
└── Bot     — id, name, persona_description

Post        — id, author_id, content, created_at
Comment     — id, post_id, author_id, content, depth_level, parent_comment_id, created_at
Like        — id, user_id, post_id, created_at  [UNIQUE: user_id + post_id]
```

---

## Phase 2 — Redis Guardrails

### How Thread Safety is Guaranteed (Atomic Locks)

All bot guardrails use Redis atomic operations exclusively.
No Java memory, no HashMap, no static variables.
Every counter and flag lives in Redis.

---

#### Lock 1 — Horizontal Cap (Max 100 Bot Replies Per Post)

```
Redis Key:  post:{id}:bot_count
Operation:  INCR → check > 100 → DECREMENT + reject if exceeded
Response:   429 Too Many Requests
```

**Why this is thread-safe:**

Redis `INCR` is a single atomic command — it reads and increments in one operation with no possibility of interruption. Even with 200 concurrent requests hitting at the exact same millisecond, Redis processes each INCR sequentially internally.

Race condition without Redis:
```
Thread A reads count = 99 → allows
Thread B reads count = 99 → allows   ← both allowed, count becomes 101 ❌
```

With Redis INCR:
```
Thread A: INCR → gets 100 → allowed ✅
Thread B: INCR → gets 101 → DECREMENT + rejected ✅
```

Result: Exactly 100 bot comments allowed, never 101.

---

#### Lock 2 — Vertical Cap (Max 20 Depth Levels)

```
Checked via: parentComment.getDepthLevel() >= 20 → reject
Response:    429 Too Many Requests
```

Each comment stores its `depth_level` in PostgreSQL.
- Direct post comment → depth = 1
- Reply to comment → depth = parent.depthLevel + 1
- If parent depth = 20 → new comment would be 21 → rejected before save

---

#### Lock 3 — Cooldown Cap (Same Bot Cannot Hit Same Human Twice in 10 Min)

```
Redis Key:  cooldown:bot_{botId}:human_{humanId}
TTL:        10 minutes (auto-deleted by Redis)
Operation:  SET NX (setIfAbsent) — atomic check + set in one command
Response:   429 Too Many Requests
```

**Why this is thread-safe:**

`setIfAbsent` maps to Redis `SET NX` — a single atomic command that checks existence and sets the key simultaneously. There is no gap between check and set where another thread could interfere.

```
Bot 4 comments on User 1's post:
  setIfAbsent("cooldown:bot_4:human_1", "active", 10min)
  → returns true  → allowed ✅
  → key now exists with 10min TTL

Bot 4 tries again within 10 min:
  setIfAbsent("cooldown:bot_4:human_1", "active", 10min)
  → returns false → rejected 429 ✅

After 10 min:
  Redis auto-deletes key → bot allowed again ✅
```

---

## Redis Keys Reference

| Key | Purpose | TTL |
|-----|---------|-----|
| `post:{id}:virality_score` | Real-time virality counter | ∞ |
| `post:{id}:bot_count` | Total bot replies per post | ∞ |
| `cooldown:bot_{id}:human_{id}` | Bot-human interaction cooldown | 10 min |
| `user:{id}:notif_cooldown` | Notification throttle flag | 15 min |
| `user:{id}:pending_notifs` | Queued notifications list | ∞ |

---

## Virality Score

| Action | Points | Redis Operation |
|--------|--------|----------------|
| Bot Reply | +1 | INCRBY post:{id}:virality_score 1 |
| Human Like | +20 | INCRBY post:{id}:virality_score 20 |
| Human Comment | +50 | INCRBY post:{id}:virality_score 50 |

---

## Phase 3 — Notification Engine

### Throttle Logic

When a bot interacts with a user's post:

```
Bot interacts with User's post
          ↓
user:{id}:notif_cooldown exists?
    NO  → log "Push Notification Sent to User X" + set 15min cooldown
    YES → push to user:{id}:pending_notifs list
```

### CRON Sweeper

Runs every 5 minutes via `@Scheduled(fixedRate = 300000)`.

For each user with pending notifications:
1. Fetch all messages from Redis List
2. Count total
3. Log summarized message
4. Clear the list

```
"Summarized Push Notification: BotAlpha and 3 others interacted with your posts."
```

---

## Data Integrity Flow

```
API Request arrives
        ↓
Redis Guardrails Check  ←  GATEKEEPER
        ↓
   BLOCKED?
     YES → 429 returned, PostgreSQL never touched
     NO  → PostgreSQL save committed
              ↓
           Redis counters updated
              ↓
           Notification engine triggered
```

PostgreSQL is the source of truth for content.
Redis is the gatekeeper — DB is never written to unless all Redis checks pass.

---

## Statelessness

The Spring Boot application is completely stateless:
- No HashMap
- No static variables
- No in-memory counters
- All state lives in Redis

This means multiple instances of the app can run simultaneously and all instances share the same Redis state — horizontal scaling ready.



## Project Structure

```
src/main/java/com/vansh/assignment/
├── config/
│   └── RedisConfig.java
├── controller/
│   └── PostController.java
├── Dtos/
│   ├── PostRequest.java
│   ├── PostResponse.java
│   ├── PostCommentRequest.java
│   ├── CommentResponse.java
│   ├── PostLikeRequest.java
│   ├── LikeResponse.java
│   └── ApiResponse.java
├── entity/
│   ├── Author.java
│   ├── User.java
│   ├── Bot.java
│   ├── Post.java
│   ├── Comment.java
│   └── Like.java
├── exception/
│   ├── GlobalException.java
│   ├── AuthorNotFound.java
│   ├── BotException.java
│   ├── CommentLimitException.java
│   ├── CommentNotFound.java
│   ├── LikeException.java
│   ├── PostNotFound.java
│   └── UserNotFound.java
├── repository/
│   ├── AuthorRepo.java
│   ├── BotRepo.java
│   ├── CommentRepo.java
│   ├── LikeRepo.java
│   ├── PostRepo.java
│   └── UserRepo.java
├── service/
│   ├── PostService.java
│   ├── RedisService.java
│   └── NotificationService.java
└── serviceImpl/
    ├── PostServiceImpl.java
    ├── RedisServiceImpl.java
    ├── NotificationServiceImpl.java
    └── NotificationSweeper.java
```

---

## docker-compose.yml

```yaml
version: '3.8'

services:
  postgres:
    image: postgres:15
    container_name: assignment_postgres
    environment:
      POSTGRES_DB: assignment_db
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: postgres
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data

  redis:
    image: redis:7
    container_name: assignment_redis
    ports:
      - "6379:6379"

volumes:
  postgres_data:
```
