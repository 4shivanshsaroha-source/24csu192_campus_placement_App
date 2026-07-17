# LLD — Use-Case List

> **Artefact required by PDF §5.1 (Day 2 gate)**
> Two mandatory use cases: "Apply to a Placement Drive" and "Ask the AI Assistant".

---

## UC-01 — Apply to a Placement Drive

| Field | Details |
|---|---|
| **Use Case ID** | UC-01 |
| **Use Case Name** | Apply to a Placement Drive |
| **Actor** | Student |
| **Secondary Actors** | Placement Coordinator (can later update status) |
| **Preconditions** | Student is registered in the system. Placement drive exists and its deadline has not passed. |
| **Postconditions (success)** | A new Application record is created with status `SUBMITTED`. |
| **Postconditions (failure)** | No Application record is created; an appropriate error response is returned. |

### Normal Flow

1. Student sends `POST /api/drives/{driveId}/applications?studentId={studentId}`.
2. `ApplicationController` delegates to `ApplicationService.submitApplication(studentId, driveId)`.
3. `ApplicationService` fetches the `Student` from `StudentRepository` (throws 404 if not found).
4. `ApplicationService` fetches the `PlacementDrive` from `DriveRepository` (throws 404 if not found).
5. `ApplicationService` calls `CompositeEligibilityPolicy.check(student, drive)`.
6. Eligibility check passes → new `Application` with status `SUBMITTED` is stored in `ApplicationRepository`.
7. System returns `201 Created` with the new application body.

### Alternate Flows

| Step | Condition | Outcome |
|---|---|---|
| 3 | `studentId` not found | `ResourceNotFoundException` → `404 Not Found` |
| 4 | `driveId` not found | `ResourceNotFoundException` → `404 Not Found` |
| 5 | Eligibility check fails (CGPA, backlogs, programme, graduation year) | `ApplicationService` throws `400 Bad Request` with reasons list |
| 6 | Student already applied to this drive | `DuplicateApplicationException` → `409 Conflict` with `"code":"DUPLICATE_APPLICATION"` |

---

## UC-02 — Ask the AI Assistant (Advisory Chatbot)

| Field | Details |
|---|---|
| **Use Case ID** | UC-02 |
| **Use Case Name** | Ask the AI Advisory Chatbot |
| **Actor** | Student |
| **Secondary Actors** | Ollama LLM (external system) |
| **Preconditions** | Student is registered. Spring Boot backend is running. |
| **Postconditions (success)** | Student receives a plain-text advisory answer; no application records are created or modified. |
| **Postconditions (failure)** | Student receives a `503 Service Unavailable` response if Ollama is offline. |

### Normal Flow

1. Student sends `POST /api/chat` with `{ studentId, driveId (optional), message }`.
2. `ChatController` validates the request body (Jakarta Bean Validation).
3. `ChatController` performs keyword-based intent routing:
   - `"eligib"` keyword + `driveId` present → calls `CareerAssistantService.explainEligibility()`
   - `"prepar"` keyword + `driveId` present → calls `CareerAssistantService.preparationGuidance()`
   - `"profile"` or `"summary"` keyword → calls `CareerAssistantService.summarizeProfile()`
   - Default → calls `CareerAssistantService.answerFaq(message)`
4. `CareerAssistantService` fetches student/drive data from repositories, builds a prompt (`List<ChatMessage>`), and calls `ChatClient.generateResponse()`.
5. `OllamaChatClient` (Adapter) translates the `ChatMessage` list to Spring AI's `Prompt`, calls `OllamaChatModel`, and returns plain text.
6. System returns `200 OK` with `{ answer, model, advisory: true }`.

### Alternate Flows

| Step | Condition | Outcome |
|---|---|---|
| 2 | `studentId` or `message` blank | Jakarta Validation → `400 Bad Request` |
| 3 | `studentId` does not exist | `ResourceNotFoundException` → `404 Not Found` |
| 5 | Ollama unreachable / timeout / empty response | `OllamaChatClient` catches all exceptions → throws `ChatServiceUnavailableException` → `GlobalExceptionHandler` maps to `503 Service Unavailable` |
| 5 | Ollama returns null/blank text | Same as above — `ChatServiceUnavailableException` |
