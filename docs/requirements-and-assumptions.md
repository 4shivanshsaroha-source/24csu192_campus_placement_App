# CareerConnect AI — Requirements & Assumptions

## Project Summary

**CareerConnect AI** is a Java 17 + Spring Boot 3.3.x backend for managing campus placements.
It supports student registration, company/drive management, application lifecycle tracking,
eligibility checking via a Strategy pattern, and advisory chatbot responses via an Ollama LLM
hidden behind an Adapter pattern.

---

## Technology Stack

| Concern         | Technology                                |
|-----------------|-------------------------------------------|
| Runtime         | Java 17 (Eclipse Adoptium Temurin jdk-17.0.17.10-hotspot) |
| Framework       | Spring Boot 3.3.5                         |
| Serialisation   | Jackson (via Spring Boot default)         |
| Storage         | In-memory `ConcurrentHashMap` (no DB)     |
| LLM Transport   | Spring AI 1.0.9 (`spring-ai-bom`)         |
| LLM Runtime     | Ollama (local, default port 11434)        |
| Build           | Apache Maven 3.9.x                        |
| Validation      | Jakarta Bean Validation (Hibernate 8.x)  |

---

## Mandatory Design Patterns

| Pattern    | Location                                          | Graded? |
|------------|---------------------------------------------------|---------|
| Strategy   | `policy/EligibilityPolicy` + `CompositeEligibilityPolicy` | ✅ Yes |
| Adapter    | `chat/ChatClient` + `chat/OllamaChatClient`       | ✅ Yes  |
| Repository | `repository/*` interfaces + `repository/impl/*`  | ✅ Yes  |

---

## Key Invariants

1. Student email is unique — enforced in `StudentService.createStudent`.
2. `PlacementDrive.companyId` must reference an existing company — enforced in `DriveService.createDrive`.
3. Drive deadline must not precede today — enforced in `PlacementDrive` constructor.
4. One application per student per drive — enforced in `ApplicationService.submitApplication`.
5. Students must be eligible per `CompositeEligibilityPolicy` to apply.
6. Application status transitions follow the assignment table (enforced in `ApplicationService.updateStatus`).
7. Chatbot is advisory only — `CareerAssistantService` never creates or modifies application records.

---

## Assumptions

- No authentication layer (as specified: out of scope).
- No persistence layer (in-memory only; data lost on restart).
- `allowedProgrammes` empty set = all programmes allowed (most permissive default).
- `minGraduationYear = 0` effectively disables the graduation year check if not set.
- Drive deadline validation uses `LocalDate.now()` of the server at creation time.
- LLM model is configurable via `ollama.model` property; default `llama3`.
- No rate limiting on `/api/chat` (out of scope for this capstone).
