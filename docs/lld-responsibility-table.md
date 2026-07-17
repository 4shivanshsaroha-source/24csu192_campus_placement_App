# LLD — Class Responsibility Table (CRC)

> **Artefact required by PDF §5.1 (Day 2 gate)**
> Lists 10+ major classes with their single responsibility and key collaborators.

---

| # | Class | Package | Responsibility | Collaborators |
|---|---|---|---|---|
| 1 | `ChatController` | `controller` | Accept `POST /api/chat` requests, perform keyword-based intent routing, delegate to service, return `ChatResponse`. Does **not** create/modify application records. | `CareerAssistantService`, `ChatClient` |
| 2 | `CareerAssistantService` | `service` | Build LLM prompts from student/drive data and route to the correct advisory method (`answerFaq`, `explainEligibility`, `preparationGuidance`, `summarizeProfile`). | `StudentRepository`, `DriveRepository`, `ChatClient` |
| 3 | `OllamaChatClient` | `chat` | **Adapter** — translate project `ChatMessage` list to Spring AI `Prompt`, call `OllamaChatModel`, translate result back to plain String. Only class allowed to import `org.springframework.ai.*`. Wire connect/read timeouts from `OllamaProperties`. | `OllamaApi`, `OllamaChatModel`, `OllamaProperties` |
| 4 | `ChatClient` | `chat` | **Adapter interface** — defines `generateResponse(List<ChatMessage>)` and `getModelName()` so all callers depend on an abstraction, not on Ollama specifically. | _(implemented by `OllamaChatClient`)_ |
| 5 | `ApplicationService` | `service` | Submit, retrieve, and update placement applications. Enforce the duplicate-application invariant and delegate eligibility checking to `CompositeEligibilityPolicy`. | `ApplicationRepository`, `StudentRepository`, `DriveRepository`, `CompositeEligibilityPolicy` |
| 6 | `CompositeEligibilityPolicy` | `policy` | **Strategy** — runs an ordered list of `EligibilityPolicy` checks (CGPA, backlogs, programme, graduation year, deadline) and aggregates results into an `EligibilityResult`. | `EligibilityPolicy` (×5 implementations) |
| 7 | `EligibilityPolicy` | `policy` | **Strategy interface** — single method `EligibilityResult check(Student, PlacementDrive)` that each concrete rule implements independently. | _(implemented by concrete policies)_ |
| 8 | `StudentService` | `service` | Create and update student profiles. Enforce unique-email invariant. | `StudentRepository` |
| 9 | `GlobalExceptionHandler` | `exception` | Map domain exceptions to HTTP status codes: `ResourceNotFoundException→404`, `DuplicateApplicationException→409`, `ChatServiceUnavailableException→503`, `MethodArgumentNotValidException→400`. | _(Spring MVC `@RestControllerAdvice`)_ |
| 10 | `OllamaProperties` | `config` | Bind `ollama.*` config keys (`base-url`, `model`, `connect-timeout-seconds`, `read-timeout-seconds`) from `application.properties` into a typed bean (NFR-08). | `@ConfigurationProperties` |
| 11 | `PlacementDrive` | `domain.entity` | Immutable-after-creation entity representing a company's campus drive. Validates that deadline is not in the past in its constructor. | `Company` (by ID reference) |
| 12 | `Application` | `domain.entity` | Tracks a student's application to a drive. Enforces valid status transitions (`SUBMITTED→UNDER_REVIEW→OFFERED/REJECTED`, `OFFERED→ACCEPTED/DECLINED`). | `Student`, `PlacementDrive` |
| 13 | `EligibilityResult` | `domain.valueobject` | Immutable value object holding `eligible` flag and a list of human-readable `reasons`. Returned by every `EligibilityPolicy` implementation. | _(used by `CompositeEligibilityPolicy`, `DriveController`)_ |
| 14 | `InMemoryStudentRepository` | `repository.impl` | Concrete **Repository** implementation using `ConcurrentHashMap<UUID, Student>`. Thread-safe, no database required. | `StudentRepository` interface |
| 15 | `DriveController` | `controller` | Expose CRUD endpoints for placement drives and the `GET .../eligibility/{studentId}` check endpoint. Delegates all logic to `DriveService`. | `DriveService`, `EligibilityPolicy` |
