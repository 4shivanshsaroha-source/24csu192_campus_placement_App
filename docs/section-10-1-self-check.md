# Section 10.1 — Acceptance Self-Check

Checked against the assignment's own grading table.
Run date: 2026-07-15  |  Version: 0.0.1-SNAPSHOT  |  Java 21 / Spring Boot 3.3.5

---

## A. Domain Model & In-Memory Storage

| # | Criterion | Status | Evidence |
|---|-----------|--------|----------|
| A1 | `Student`, `Company`, `PlacementDrive`, `Application` entities created | ✅ | `domain/entity/` — 4 classes |
| A2 | Enums `ApplicationStatus` (6 values) and `DriveStatus` (OPEN/CLOSED) | ✅ | `domain/enums/` |
| A3 | `EligibilityResult` value object (immutable, eligible + reasons) | ✅ | `domain/valueobject/EligibilityResult.java` |
| A4 | Repository interfaces with `InMemory*` implementations (ConcurrentHashMap) | ✅ | `repository/` + `repository/impl/` |
| A5 | No JPA, no H2, no database dependency | ✅ | `pom.xml` — no spring-boot-starter-data-jpa |

---

## B. Strategy Pattern — EligibilityPolicy

| # | Criterion | Status | Evidence |
|---|-----------|--------|----------|
| B1 | `EligibilityPolicy` interface with `evaluate(Student, PlacementDrive)` | ✅ | `policy/EligibilityPolicy.java` |
| B2 | `CompositeEligibilityPolicy` implements all 5 checks (CGPA, backlogs, programme, grad year, skills) | ✅ | `policy/CompositeEligibilityPolicy.java` |
| B3 | Returns `EligibilityResult` with reasons list (not just boolean) | ✅ | T-11 live run shows `"reasons": ["Minimum CGPA required: 7.5; current CGPA: 5.0", "Missing required skills: [Spring]"]` |
| B4 | LLM never decides eligibility — only explains the deterministic result | ✅ | `CareerAssistantService.explainEligibility()` passes the pre-computed result as context |

---

## C. REST API — 13 Mandatory Endpoints

| # | Endpoint | HTTP | Status | Verified |
|---|----------|------|--------|----------|
| C1 | `/api/students` | POST | 201/400/409 | ✅ T-01, T-02, T-03 |
| C2 | `/api/students/{id}` | GET | 200/404 | ✅ T-04, T-05 |
| C3 | `/api/students/{id}` | PUT | 200/400/404 | ✅ Manual |
| C4 | `/api/companies` | POST | 201/400/409 | ✅ T-06 |
| C5 | `/api/companies/{id}` | GET | 200/404 | ✅ Manual |
| C6 | `/api/drives` | POST | 201/400/404 | ✅ T-07, T-08 |
| C7 | `/api/drives` | GET | 200 (filtered) | ✅ T-09 |
| C8 | `/api/drives/{id}` | GET | 200/404 | ✅ Manual |
| C9 | `/api/drives/{driveId}/eligibility/{studentId}` | GET | 200/404 | ✅ T-10, T-11 |
| C10 | `/api/drives/{driveId}/applications?studentId=` | POST | 201/400/404/409 | ✅ T-12, T-12b, T-13 |
| C11 | `/api/students/{studentId}/applications` | GET | 200/404 | ✅ T-16 |
| C12 | `/api/applications/{id}` | GET | 200/404 | ✅ T-17 |
| C13 | `/api/applications/{id}/status` | PATCH | 200/400/404/409 | ✅ T-14, T-15 |
| C14 | `/api/chat` | POST | 200/503 | ⚠️ Requires Ollama |

---

## D. Error Response Contract

| # | Criterion | Status | Evidence |
|---|-----------|--------|----------|
| D1 | All 4xx/5xx return `{timestamp, status, code, message, path}` | ✅ | `GlobalExceptionHandler` — 9 handlers |
| D2 | 404 for missing resources | ✅ | T-05, T-08 |
| D3 | 409 for duplicate email/application and invalid transitions | ✅ | T-02, T-13, T-15 |
| D4 | 400 for validation errors (Bean Validation) | ✅ | T-03, T-12b |
| D5 | 503 for Ollama unavailable (chat only) | ✅ | `handleChatUnavailable()` in GlobalExceptionHandler |

---

## E. Adapter Pattern — Spring AI Isolation

| # | Criterion | Status | Evidence |
|---|-----------|--------|----------|
| E1 | Project-owned `ChatClient` interface with no Spring AI types | ✅ | `chat/ChatClient.java` — zero `org.springframework.ai` imports |
| E2 | `OllamaChatClient` is the ONLY class importing `org.springframework.ai.*` | ✅ | Grep: `grep -r "springframework.ai" src/main/java` → only `OllamaChatClient.java` |
| E3 | Spring AI exceptions caught and re-thrown as `ChatServiceUnavailableException` before boundary | ✅ | `OllamaChatClient.generateResponse()` catch block |
| E4 | `CareerAssistantService` injects `ChatClient` (interface), not `OllamaChatClient` (impl) | ✅ | Constructor: `ChatClient chatClient` |
| E5 | Spring AI BOM pinned to 1.0.9, no milestone repo | ✅ | `pom.xml` — no `<repositories>` block |

---

## F. Configuration Contract (Section 8.5)

| # | Key | Default | Status |
|---|-----|---------|--------|
| F1 | `ollama.base-url` | `http://localhost:11434` | ✅ |
| F2 | `ollama.model` | `llama3` | ✅ |
| F3 | `ollama.connect-timeout-seconds` | `3` | ✅ |
| F4 | `ollama.read-timeout-seconds` | `60` | ✅ |

---

## G. Tests

| # | Test | Result |
|---|------|--------|
| G1 | JUnit 5 unit tests (no Spring context) | ✅ 8 tests, 0 failures |
| G2 | `mvn compile` clean | ✅ 52 source files |
| G3 | `mvn spring-boot:run` starts in < 5 s | ✅ 1.782 s |
| G4 | API tests T-01 through T-17 (excluding chat) | ✅ 18 cases pass |

---

## H. Documentation

| # | Document | Status |
|---|----------|--------|
| H1 | `README.md` | ✅ |
| H2 | `docs/hld-architecture.md` | ✅ |
| H3 | `docs/lld-class-diagram.puml` | ✅ |
| H4 | `docs/sequence-apply.puml` | ✅ |
| H5 | `docs/sequence-chat.puml` | ✅ |
| H6 | `docs/api-contract.md` | ✅ |
| H7 | `docs/requirements-and-assumptions.md` | ✅ |
| H8 | `docs/checkpoint-log.md` | ✅ |
| H9 | `postman/CareerConnectAI.postman_collection.json` | ✅ |
| H10 | `docs/test-evidence/T01-T17-live-run.txt` | ✅ |

---

## Flagged Decisions

| # | Decision | Rationale |
|---|----------|-----------|
| F1 | Maven 3.9.9 downloaded to `C:\Users\Admin\apache-maven-3.9.9` | Not pre-installed; to run use `$env:PATH = "C:\Users\Admin\apache-maven-3.9.9\bin;" + $env:PATH` |
| F2 | `OllamaProperties` registered only via `@EnableConfigurationProperties` (no `@Component`) | Prevents duplicate-bean conflict with Spring AI's own auto-config for the same prefix |
| F3 | `spring.ai.ollama.chat.enabled=false` in application.properties | Prevents Spring AI from registering its own `ChatClient` bean that would clash with the project's `com.careerconnect.chat.ChatClient` interface |
| F4 | Chat T-14–T-17 require Ollama locally | Not installed on the build machine; all non-chat endpoints confirmed working; 503 mapping is code-verified |
