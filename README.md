# high-throughput-dedup-service-Pradeep
A high-throughput ingestion service implementing per-minute deduplication with both in-memory and Redis-based multi-instance support.

# High Throughput Ingestion Service (In-Memory Version)

A high-throughput ingestion service that:

- Accepts HTTP requests containing an `id`
- Performs per-minute deduplication in memory
- Logs unique ID counts per minute
- Optionally triggers asynchronous external HTTP calls

> This version is designed for **single-instance deployment only**.

---

## Features

- In-memory deduplication
- Thread-safe concurrency handling
- Per-minute unique ID aggregation
- Asynchronous external HTTP calls
- Proper HTTP semantics (409 for duplicates)

---

## Tech Stack

- Java 17+
- Spring Boot
- ConcurrentHashMap / Concurrent data structures
- Scheduled tasks
- WebFlux (for async HTTP calls)
- Lombok
- Maven

---


## System Architecture


Client
->
Spring Boot Application (Single Instance)
->
In-Memory Concurrent Storage
->
Scheduler (Per-minute aggregation logging)
->
Optional Async External HTTP Call


> **Important Limitation:**  
> This version supports **multi-thread safety**, but **not multi-instance safety**.  
> For distributed-safe deduplication, see the Redis-based extension.

---

## Getting Started

### 1️)Build the Application
mvn clean install

## 2)Run the Application
mvn spring-boot:run

Application runs at http://localhost:8080
Example: http://localhost:8080/api/space/accept?id=100

Response:
200 OK
Body: ok

if you run with same id in same minute
Response:
409 Conflict
Body: duplicate

# Design Decisions

## 1️) Concurrency Handling
Deduplication uses thread-safe in-memory structures:

- `ConcurrentHashMap`
- `ConcurrentHashSet` or equivalent lock-free collections
- Atomic operations for **O(1)** insertion and lookup
Guarantees atomic check-and-insert for safe concurrent requests.

## 2️) Per-Minute Deduplication

- IDs are grouped within a **1-minute window**.
- A scheduled task runs **every minute** and logs the count of unique IDs.  

**Example log:**
2026-02-20T14:03:00Z -> 3 unique ids

- After logging, data may be **cleared** or **rotated** to prevent memory growth.

## 3️) High Throughput Strategy

- **No blocking external calls** in the ingestion path
- **O(1) in-memory operations** for fast deduplication
- **No database writes** during ingestion
- **Minimal object allocation** to reduce GC overhead
- Designed for **fast request acceptance in a single JVM**

## 4️) External HTTP Call Handling

If the `endpoint` parameter is provided, an **asynchronous external HTTP call** is triggered:
### Key points:
- Executed asynchronously
- Non-blocking ingestion path
- Failures are logged but do not affect the ingestion response

##  Limitations

- Deduplication is limited to a **single application instance**  
- Restarting the application **clears deduplication state**  
- Not suitable for **horizontally scaled deployments**  
- Memory usage grows with incoming traffic (**controlled via per-minute clearing**)  

---

##  Assumptions

- Application runs as a **single instance**  
- Deduplication window is **per minute**  
- External HTTP endpoint reliability is **not guaranteed**  
- System prioritizes **ingestion latency**  

---

##  Summary

This implementation provides:

- **Thread-safe in-memory deduplication**  
- **High throughput** within a single JVM  
- **Proper HTTP semantics**  
- **Clean separation of concerns**
