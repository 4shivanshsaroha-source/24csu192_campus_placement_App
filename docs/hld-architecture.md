# High-Level Architecture — CareerConnect AI

```
┌────────────────────────────────────────────────────────────────────────────────┐
│                            CLIENT (curl / Postman)                             │
└────────────────────────────────────┬───────────────────────────────────────────┘
                                     │ HTTP/JSON
                                     ▼
┌────────────────────────────────────────────────────────────────────────────────┐
│                     Load Balancer (future: nginx / AWS ALB)                   │
│           Round-robin across multiple Spring Boot instances (stateless)        │
└────────────────────────────────────┬───────────────────────────────────────────┘
                                     │
                                     ▼
┌────────────────────────────────────────────────────────────────────────────────┐
│                        Spring Boot 3.3.x (Embedded Tomcat)                    │
│                                                                                │
│  ┌───────────────────────────────────────────────────────┐                    │
│  │                    REST Controllers                    │                    │
│  │  StudentController  CompanyController  DriveController │                    │
│  │  ApplicationController      ChatController             │                    │
│  └─────────────────────────┬─────────────────────────────┘                    │
│                             │                                                  │
│  ┌──────────────────────────┼─────────────────────────────┐                   │
│  │                    Service Layer                        │                   │
│  │  StudentService  CompanyService  DriveService           │                   │
│  │  ApplicationService         CareerAssistantService      │                   │
│  └──────┬───────────────────┬───────────────────┬─────────┘                   │
│         │                   │                   │                              │
│  ┌──────▼──────┐   ┌────────▼────────┐  ┌──────▼────────────────────┐        │
│  │  Repository │   │ EligibilityPolicy│  │    ChatClient (interface)  │        │
│  │  Interfaces │   │ (Strategy)       │  │    Adapter boundary        │        │
│  └──────┬──────┘   └────────┬────────┘  └──────────────┬────────────┘        │
│         │                   │                           │                      │
│  ┌──────▼──────┐   ┌────────▼────────────────┐  ┌──────▼──────────────────┐  │
│  │InMemory*    │   │CompositeEligibilityPolicy│  │OllamaChatClient (Adapter)│  │
│  │Repository   │   │  (5 checks, reasons)     │  │  Only Spring AI importer │  │
│  │ConcurrentHM │   └─────────────────────────┘  └──────────────┬──────────┘  │
│  └──────┬──────┘                                                │             │
│         │                                                       │ Spring AI   │
└─────────┼───────────────────────────────────────────────────────┼─────────────┘
          │                                                       │
          ▼                                                       ▼
┌─────────────────┐                              ┌──────────────────────────────┐
│   In-Memory     │                              │  Ollama Load Balancer (future)│
│   Storage       │                              │  (e.g. nginx upstream pool)   │
│   (HashMap)     │                              └──────────────┬───────────────┘
│  [lost on       │                                             │
│   restart]      │                              ┌──────────────▼───────────────┐
└─────────────────┘                              │  Ollama Instance(s)           │
                                                 │  http://localhost:11434        │
                                                 │  Model: llama3                │
                                                 └──────────────────────────────┘
```

---

## Scalability Notes

| Concern | Current (MVP) | Future Improvement |
|---------|--------------|-------------------|
| Storage | In-memory `ConcurrentHashMap` — lost on restart | Replace with PostgreSQL (Spring Data JPA) or Redis |
| LLM | Ollama single instance | Ollama load balancer or cloud API (OpenAI, Vertex AI) via same Adapter interface |
| Caching candidate | Eligibility results, drive listings | Redis with TTL; the service layer is already a natural cache boundary |
| Concurrency | Thread-safe maps, no transactions | Add `@Transactional` when moving to JPA |
| Deployment | Single JVM on localhost | Docker container + Kubernetes; Spring Boot is already stateless (minus in-memory data) |

---

## Load Balancing

### API Tier
The Spring Boot application is **stateless** — all mutable state lives in `ConcurrentHashMap` repositories, not in HTTP sessions or JVM heap shared across instances. This means it is horizontally scalable behind a load balancer with no session-affinity (sticky sessions) needed.

**Current (MVP):** Single Tomcat instance on port 8080, no LB.

**Future:**
- Deploy 2–N Docker containers of the Spring Boot app.
- Place an **nginx** reverse proxy or an **AWS ALB** (Application Load Balancer) in front, using round-robin by default.
- When storage is migrated to PostgreSQL, connection pooling (HikariCP) handles concurrent access from multiple app instances.
- Hot-spot risk: the in-memory maps are local to each JVM — a migration to shared storage (Redis or PostgreSQL) is required before multi-instance deployment is safe.

### Ollama (LLM) Tier
Ollama runs as a single process and cannot itself be load-balanced without an upstream proxy.

**Future:**
- Run multiple Ollama instances on distinct ports or hosts.
- Place an nginx `upstream` block or a lightweight proxy (e.g. LiteLLM) in front.
- The `OllamaChatClient` only needs its `ollama.base-url` updated to point to the proxy — no other code changes needed (Adapter pattern benefit).

---

## Partitioning

**Current (MVP):** In-memory storage has no partitioning concept; all data resides in a single JVM.

**Future partition strategy (if migrated to PostgreSQL / Cassandra):**

| Table | Natural Partition Key | Hot-Partition Risk |
|---|---|---|
| `students` | `graduation_year` | Low — year values are few and spread |
| `applications` | `drive_id` | **High** — a popular drive could attract thousands of applications to a single shard. Mitigate by sub-partitioning on `student_id` hash |
| `placement_drives` | `deadline_year` | Low — drives are created infrequently |
| `chat_logs` (future) | `student_id` hash | Low — uniform distribution |

**Hot-partition mitigation for `applications`:** Composite key `(drive_id, student_id_bucket)` where `student_id_bucket = hash(student_id) % N`. This spreads heavy drives across N shards while keeping eligibility queries efficient with a secondary index on `student_id`.

---

## SQL vs. NoSQL Trade-off

- **SQL (PostgreSQL)** preferred: domain has clear relational structure (Student ↔ Application ↔ Drive ↔ Company), ACID transactions needed for status transitions.
- **NoSQL** option: document store (MongoDB) fits `skills` arrays and `allowedProgrammes` sets natively, but joins become application-level.

---

## CAP Trade-off

In-memory is CA (no Partition). Moving to SQL: CP (consistency + partition tolerance). For the advisory chatbot, AP (availability + partition tolerance) is acceptable — stale answers are better than 503s.

