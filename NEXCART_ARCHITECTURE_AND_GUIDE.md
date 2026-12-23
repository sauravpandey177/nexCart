# NexCart — Architecture, Feature Guide & Interview Prep

This document explains every feature added to **NexCart**, how it works end-to-end (with flow diagrams and code snippets), and **what makes each feature special in backend interviews**.

---

## High-Level System Architecture

```mermaid
flowchart LR
    Client["Client / Swagger UI"] --> RateLimit["RateLimitFilter (Redis)"]
    RateLimit --> JwtFilter["JwtAuthFilter (Spring Security + Redis Blacklist)"]
    JwtFilter --> Controllers["REST Controllers"]
    Controllers --> MySQL[("MySQL 8.0 (JPA + @Version)")]
    Controllers --> Redis[("Redis (Cache, Hash Cart, Idempotency, Redisson Locks)")]
    Controllers --> SpringAI["Spring AI (Local Ollama)"]
```

---

## 1. Stateless JWT Security + RBAC + Redis Logout Blacklist

### Files Added / Updated
- `JwtUtil.java` — Generates & validates HMAC-SHA256 JWT tokens with `role` claims.
- `JwtAuthFilter.java` — Intercepts every request, checks the `Authorization: Bearer <token>` header, verifies it isn't blacklisted in Redis, and sets the Spring `SecurityContext`.
- `AuthController.java` — `/api/auth/login` returns `AuthResponseDto` (token, email, role); `/api/auth/logout` blacklists the token in Redis.
- `SecurityConfig.java` — Enables `@EnableMethodSecurity` and stateless sessions; restricts `POST/PUT/DELETE` on products/categories to `ADMIN`.

### Flow Diagram

```mermaid
sequenceDiagram
    participant U as User
    participant A as AuthController
    participant F as JwtAuthFilter
    participant R as Redis

    U->>A: POST /api/auth/login (email, password)
    A-->>U: 200 OK { token, email, role }
    U->>F: GET /api/cart (Authorization: Bearer token)
    F->>R: EXISTS blacklist:token:<jwt>
    alt Token is Blacklisted
        F-->>U: 401/403 Unauthorized
    else Token is Valid
        F->>F: Validate signature & set SecurityContext
    end
    U->>A: POST /api/auth/logout
    A->>R: SET blacklist:token:<jwt> EX remainingValidityMs
```

### Key Code Snippet (`AuthController.java`)
```java
long remainingMs = jwtUtil.getRemainingValidityMs(token);
if (remainingMs > 0) {
    redisTemplate.opsForValue().set(
            "blacklist:token:" + token,
            "LOGGED_OUT",
            remainingMs,
            TimeUnit.MILLISECONDS
    );
}
```

### Speciality & Interview Talking Point
* **Why Redis Blacklist?** Pure JWTs are stateless—once issued, you normally can't revoke them until they expire. By storing logged-out tokens in Redis with a TTL equal to their remaining validity, you get **instant logout revocation** while keeping Redis memory bounded (expired tokens auto-delete).

---

## 2. Redis Product Caching (Cache-Aside + JSON Serialization)

### Files Added / Updated
- `RedisConfig.java` — Configures `RedisTemplate` and `RedisCacheManager` using `GenericJackson2JsonRedisSerializer` (with `JavaTimeModule`) and a 10-minute TTL.
- `ProductServiceImpl.java` — Added `@Cacheable`, `@CachePut`, and `@CacheEvict`.

### Flow Diagram

```mermaid
flowchart TD
    Req["GET /api/products/{id}"] --> Check{"In Redis Cache?"}
    Check -->|Cache Hit| ReturnCache["Return JSON from Redis (<5ms)"]
    Check -->|Cache Miss| QueryDB["Query MySQL"]
    QueryDB --> SaveCache["Store JSON in Redis (TTL: 10m)"]
    SaveCache --> ReturnDB["Return Response"]
```

### Key Code Snippet (`ProductServiceImpl.java`)
```java
@Cacheable(value = "products", key = "#id")
public ProductResponseDto getProductById(Long id) { ... }

@CachePut(value = "products", key = "#id")
public ProductResponseDto updateProduct(Long id, ProductRequestDto dto) { ... }

@CacheEvict(value = "products", key = "#id")
public void deleteProduct(Long id) { ... }
```

### Speciality & Interview Talking Point
* **Why custom JSON serialization?** Spring's default `JdkSerializationRedisSerializer` stores unreadable binary blobs and breaks if you rename a DTO class. Using Jackson JSON makes Redis keys human-readable in `redis-cli` and decouples cached data from Java bytecode.
* **Cache Consistency:** When an order reduces a product's stock in `OrderServiceImpl`, we explicitly evict that product from Redis (`cacheManager.getCache("products").evict(productId)`) so users never see stale stock counts.

---

## 3. Redis-Backed API Rate Limiting

### Files Added
- `RateLimitFilter.java` — Protects `/api/auth/**` and `/api/ai/**` (max 20 requests per minute per IP).

### Flow Diagram

```mermaid
flowchart TD
    Req["Request to /api/auth/* or /api/ai/*"] --> Incr["Redis INCR rate_limit:{ip}:{path}"]
    Incr --> First{"count == 1?"}
    First -->|Yes| Expire["EXPIRE key 60s"]
    First -->|No| LimitCheck{"count > 20?"}
    Expire --> LimitCheck
    LimitCheck -->|Yes| Reject["429 Too Many Requests"]
    LimitCheck -->|No| Allow["Proceed to Controller"]
```

### Speciality & Interview Talking Point
* **Why at the Filter level?** Blocking abusive traffic in `OncePerRequestFilter` stops brute-force login attempts and expensive AI requests **before** they ever hit your database or local Ollama instance.

---

## 4. High-Speed Shopping Cart (Redis Hash)

### Files Added
- `CartService.java`, `CartServiceImpl.java`, `CartController.java`

### Flow Diagram

```mermaid
flowchart LR
    Add["POST /api/cart/items"] --> CheckStock["Check Product Stock in MySQL"]
    CheckStock --> HashPut["Redis HSET cart:user:{email} productId qty"]
    HashPut --> TTL["Refresh TTL (7 Days)"]
```

### Key Code Snippet (`CartServiceImpl.java`)
```java
hashOps.put(cartKey, field, newQty);
redisTemplate.expire(cartKey, Duration.ofDays(7));
```

### Speciality & Interview Talking Point
* **Why a Redis Hash instead of a String JSON or MySQL table?**
  * A Redis Hash (`cart:user:email` -> `productId : quantity`) lets you update or delete a single item in **$O(1)$ time** without deserializing/re-serializing the entire cart JSON or hammering MySQL on every `+` / `-` click.
  * The 7-day TTL automatically cleans up abandoned carts.

---

## 5. Concurrency-Safe Checkout (Idempotency Key + Redisson Distributed Lock + `@Version`)

### Files Added / Updated
- `OrderService.java`, `OrderServiceImpl.java`, `OrderController.java`
- `Product.java` (added `@Version` for Optimistic Locking)

### Flow Diagram

```mermaid
sequenceDiagram
    participant U as User
    participant O as OrderServiceImpl
    participant R as Redis / Redisson
    participant DB as MySQL

    U->>O: POST /api/orders/checkout (Header: Idempotency-Key)
    O->>R: SETNX idempotency:order:email:key (TTL 5m)
    alt Key Already Exists
        O-->>U: 409 Conflict (Duplicate Request)
    end
    O->>O: Sort productIds (prevents deadlocks)
    O->>R: Redisson tryLock("lock:product:" + id)
    O->>DB: Check stock -> Deduct stock (@Version) -> Save Order & Payment
    O->>R: Evict product cache + Delete cart
    O->>R: Unlock Redisson locks (finally)
    O-->>U: 201 Created (OrderResponseDto)
```

### Key Code Snippet (`OrderServiceImpl.java`)
```java
// 1. Idempotency check
Boolean isFirstRequest = redisTemplate.opsForValue()
        .setIfAbsent(idemKey, "PROCESSING", Duration.ofMinutes(5));

// 2. Distributed Lock (sorted productIds prevent deadlocks)
RLock lock = redissonClient.getLock(PRODUCT_LOCK_PREFIX + productId);
boolean locked = lock.tryLock(3, 10, TimeUnit.SECONDS);
```

### Speciality & Interview Talking Point
* **Solves 3 classic interview problems at once:**
  1. **Double-Click / Network Retry (Idempotency):** `SETNX` ensures a user isn't charged twice if they click "Checkout" twice.
  2. **Flash-Sale Overselling (Redisson Lock):** Even across multiple Spring Boot server instances, only one thread at a time can check and deduct stock for a given `productId`.
  3. **Deadlock Prevention:** Sorting `productIds` before acquiring locks guarantees two users buying `(Product A, Product B)` in opposite cart orders will never deadlock each other.

---

## 6. Spring AI Shopping Assistant (RAG-Style Grounding + Redis Response Cache)

### Files Added
- `AiAssistantService.java`, `AiAssistantServiceImpl.java`, `AiController.java`

### Flow Diagram

```mermaid
flowchart TD
    Query["POST /api/ai/chat { query }"] --> Cache{"Cached in Redis?"}
    Cache -->|Yes| FastReturn["Return cached answer (saved LLM cost)"]
    Cache -->|No| FetchDB["Load live Product Catalog from MySQL"]
    FetchDB --> Prompt["Inject catalog into System Prompt -> Spring AI ChatClient"]
    Prompt --> StoreRedis["Cache answer in Redis (15m TTL)"]
    StoreRedis --> ReturnAI["Return AI Recommendation"]
```

### Speciality & Interview Talking Point
* **Grounded AI (No Hallucinations):** Instead of letting the LLM invent fake products or prices, we inject live MySQL catalog data (IDs, prices, stock) into the system prompt.
* **Cost & Latency Optimization:** Identical queries are cached in Redis for 15 minutes (`ai:chat:{hash}`), avoiding redundant local LLM inference calls.
* **Zero-Cost Local Inference (Ollama):** Uses `spring-ai-starter-model-ollama` pointing to your locally installed Ollama (`http://localhost:11434`, or `http://host.docker.internal:11434` inside Docker) with zero external API keys required.

---

## 7. Multi-Stage Docker & Docker Compose

### Files Added
- `Dockerfile` — Multi-stage build (Maven compiles JAR -> lightweight `eclipse-temurin:21-jre-alpine` runs it).
- `docker-compose.yml` — Orchestrates `mysql` (with healthcheck), `redis` (with `--appendonly yes` AOF persistence), and `nexcart-app`.

### How to Run Locally with Docker
```bash
docker compose up --build
```
Then open Swagger UI at: `http://localhost:8081/swagger-ui.html`
