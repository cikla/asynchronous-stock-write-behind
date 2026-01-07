# ⚡ Asynchronous Stock Write-Behind (Flash Sale Demo)

[🇹🇷 Türkçe'ye Geç](README.md)

This project is a demo application designed to demonstrate the performance difference between **Traditional Database Locking (Pessimistic Locking)**, **Optimistic Locking**, and **Redis Atomic Operations** in high-traffic stock management (Flash Sale) scenarios.

## 🎯 Objective

In a scenario where thousands of users attempt to buy a single product simultaneously on an e-commerce site:
1.  **DB Locking (The Bad Way):** Show how the system bottlenecks and latency increases when using row-level locking in a database.
2.  **Optimistic Locking (The Conflicted Way):** Show that while faster than blocking, high contention leads to massive failure rates for users.
3.  **Redis (The Good Way):** Prove high-speed and seamless stock management without locking using Redis's single-threaded nature and atomic `DECR` command.

## 🏗️ Architecture

The project offers three different approaches on Spring Boot:

*   **Pessimistic Lock (`/api/sale/db/{id}`)**: Uses `SELECT ... FOR UPDATE` on PostgreSQL ensures data consistency but creates a bottleneck. Queues every request.
*   **Optimistic Lock (`/api/sale/optimistic/{id}`)**: Uses `@Version` for collision detection. Faster than blocking, but in a flash sale, only 1 user succeeds while others fail with `409 Conflict`.
*   **Redis Atomic (`/api/sale/redis/{id}`)**: Keeps stock count in memory on Redis and performs atomic operations. Extremely fast and error-free.

## 🚀 Installation and Execution

**Docker**, **Java 17+**, and **Maven** are required to run this project locally.

### 1. Start Infrastructure
Start PostgreSQL and Redis using Docker:
```bash
docker-compose up -d
```

### 2. Run Application
```bash
./mvnw spring-boot:run
# or if Maven is installed:
mvn spring-boot:run
```
The application will run at `http://localhost:8080`.
On startup, **"iPhone 15" (ID: 1)** is added to the database and Redis with **100 items** of stock.

## 🧪 How to Test?

The demo includes a built-in visual dashboard and a load testing tool.

### 1. Dashboard (Visual Monitoring)
Go to `http://localhost:8080` in your browser. You can monitor the real-time stock status here.

### 2. Load Test
You can stress test the system using the simple Java load testing tool located in the project root.

First, compile it:
```bash
javac LoadTester.java
```

**Scenario 1: Database Locking (Slow)**
Send 1000 requests via the database:
```bash
java LoadTester db
```
*   **Expected Result:** Slow processing times, low Requests Per Second (RPS), slow stock depletion on the Dashboard.

**Scenario 2: Optimistic Locking (High Failure)**
Restart app and try Optimistic strategy:
```bash
java LoadTester optimistic
```
*   **Expected Result:** Faster than Pessimistic, but >90% of requests will end in **"Failure"**.

**Scenario 3: Redis (Fast)**
Restart the application (to reset stocks) and send 1000 requests via Redis:
```bash
java LoadTester redis
```
*   **Expected Result:** Instant response, very high RPS, instant out-of-stock on the Dashboard.

## 📝 Technical Details

| Feature | DB (Pessimistic) | DB (Optimistic) | Redis (Atomic) |
|---------|------------------|-----------------|----------------|
| **Technology** | PostgreSQL | PostgreSQL | Redis |
| **Mechanism** | Row Lock | Versioning | Atomic Decrement |
| **Concurrency** | Low (Queues) | High (Collisions) | High (Non-blocking) |
| **Error Risk** | Timeout | **409 Conflict** | None |
| **Performance** | ~90 Req/Sec | ~200 Req/Sec | ~600+ Req/Sec |

---
