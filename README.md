# NexCart — AI-Powered E-Commerce Application

**Tech Stack:** Java 21, Spring Boot 4.1, Spring Security (JWT + RBAC), Spring AI 2.0 (Ollama), MySQL 8, Redis (Redisson + Spring Cache), Docker, HTML, CSS & Vanilla JS.

---

## How to Run (Without Antigravity — 1 Click!)

Simply **double-click `start-nexcart.bat`** inside this folder.

It automatically:
1. Checks / starts **MySQL** (`port 3306`)
2. Starts **Docker Desktop** (if closed) and runs **`nexcart-redis`** (`port 6379`)
3. Starts **Ollama AI Server** (`port 11434`)
4. Launches **NexCart Spring Boot** (`port 8081`) and opens your browser!

To stop everything cleanly, double-click **`stop-nexcart.bat`**.

---

## URLs

| Page | URL |
|---|---|
| **Store Catalog (Home)** | http://localhost:8081 |
| **Categories** | http://localhost:8081/categories.html |
| **Budget Deals (Rs.)** | http://localhost:8081/deals.html |
| **AI Shopping Assistant** | http://localhost:8081/ai.html |
| **Wishlist** | http://localhost:8081/wishlist.html |
| **Cart & Razorpay Checkout** | http://localhost:8081/cart.html |
| **My Orders & Invoice** | http://localhost:8081/orders.html |
| **Admin Dashboard (RBAC)** | http://localhost:8081/admin.html |
| **Swagger API Docs** | http://localhost:8081/swagger-ui/index.html |
| **Health Check** | http://localhost:8081/actuator/health |

---

## Demo Accounts

- **User:** `user@nexcart.com` / `user123`
- **Admin:** `admin@nexcart.com` / `admin123`

*(Fresh databases are automatically seeded with 6 categories, 30 INR-priced products, studio images, and both demo accounts by `DataInitializer.java`.)*

---

## Razorpay Payment Gateway (Free Test Mode)

- By default, NexCart uses a **built-in Razorpay Test Checkout Modal** (zero signup, no real money charged).
- To connect your own free **Razorpay Test Mode** account, set these environment variables (or update `src/main/resources/application.properties`):
  - `RAZORPAY_KEY_ID=rzp_test_xxxxxxxx`
  - `RAZORPAY_KEY_SECRET=xxxxxxxxxxxxxxxx`

---

## Optional: Run Everything via Docker Compose

> Note: Stop local Windows `MySQL80` service first if port `3306` is already in use.

```bash
docker compose up --build
```
