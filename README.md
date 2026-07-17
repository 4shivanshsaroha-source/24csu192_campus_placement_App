# CareerConnect AI

A Java 17 + Spring Boot 3.3.x campus placement management backend with an advisory LLM chatbot. Built as a capstone project demonstrating Strategy, Adapter, and Repository design patterns.

---

## Overview

| Feature | Details |
|---------|---------|
| Students | Register, update, eligibility check |
| Companies | CRUD |
| Placement Drives | Post drives with eligibility criteria |
| Applications | Submit, track status transitions |
| Advisory Chat | Powered by Ollama (llama3 by default) via Spring AI 1.0.9 |

---

## Tech Stack

- **Java 17** (Eclipse Adoptium Temurin)
- **Spring Boot 3.3.5** — Web + Validation
- **Spring AI 1.0.9** (`spring-ai-bom`) — Ollama adapter only
- **In-memory storage** — `ConcurrentHashMap` (no database)
- **Maven 3.9.x**

---

## Prerequisites

1. **Java 17** — [Eclipse Adoptium](https://adoptium.net/)
2. **Apache Maven 3.9+** — [maven.apache.org](https://maven.apache.org/)
3. **Ollama** (for chatbot only) — [ollama.ai](https://ollama.ai/)

---

## Setup

### 1. Clone / open the project

```powershell
cd "C:\Users\Admin\Desktop\campus placement app"
```

### 2. Install Maven (if not on PATH)

```powershell
# Already downloaded for this project
$env:PATH = "C:\Users\Admin\apache-maven-3.9.9\bin;" + $env:PATH
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-17.0.17.10-hotspot"
```

### 3. Build & verify

```powershell
mvn test        # Runs 8 unit tests — should all pass
mvn compile     # Compile check
```

### 4. Start Ollama (optional — for chatbot endpoints)

```powershell
# Install Ollama from https://ollama.ai
ollama serve                    # Start Ollama server (default :11434)
ollama pull llama3              # Download the model
```

### 5. Run the app

```powershell
mvn spring-boot:run
# Server starts at http://localhost:8080
```

---

## Configuration (`src/main/resources/application.properties`)

```properties
server.port=8080

# Ollama config — Section 8.5 contract
ollama.base-url=http://localhost:11434
ollama.model=llama3
ollama.connect-timeout-seconds=3
ollama.read-timeout-seconds=60
```

Change `ollama.model` to use a different Ollama model (e.g., `mistral`, `phi3`).

---

## Sample Data / Init Sequence

Run these curl commands after starting the server to seed test data:

```powershell
# 1. Create a company
$company = Invoke-RestMethod -Method POST -Uri "http://localhost:8080/api/companies" `
  -ContentType "application/json" `
  -Body '{"name":"TechCorp","sector":"Technology","description":"Leading tech firm"}'

# 2. Create a student
$student = Invoke-RestMethod -Method POST -Uri "http://localhost:8080/api/students" `
  -ContentType "application/json" `
  -Body "{`"name`":`"Alice Sharma`",`"email`":`"alice@example.com`",`"programme`":`"B.Tech`",`"graduationYear`":2025,`"cgpa`":8.5,`"activeBacklogs`":0,`"skills`":[`"Java`",`"Spring`",`"SQL`"]}"

# 3. Create a drive
$drive = Invoke-RestMethod -Method POST -Uri "http://localhost:8080/api/drives" `
  -ContentType "application/json" `
  -Body "{`"companyId`":`"$($company.id)`",`"role`":`"Software Engineer`",`"location`":`"Bangalore`",`"packageAmount`":12.0,`"deadline`":`"2027-09-30`",`"requiredSkills`":[`"Java`",`"Spring`"],`"minCgpa`":7.5,`"maxBacklogs`":1,`"allowedProgrammes`":[],`"minGraduationYear`":2024}"

# 4. Check eligibility
Invoke-RestMethod -Uri "http://localhost:8080/api/drives/$($drive.id)/eligibility/$($student.id)"

# 5. Submit application
Invoke-RestMethod -Method POST -Uri "http://localhost:8080/api/drives/$($drive.id)/applications?studentId=$($student.id)"
```

---

## Endpoint Summary

| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/students` | Create student |
| GET | `/api/students/{id}` | Get student |
| PUT | `/api/students/{id}` | Update student |
| POST | `/api/companies` | Create company |
| GET | `/api/companies/{id}` | Get company |
| POST | `/api/drives` | Create drive |
| GET | `/api/drives` | List drives (filterable) |
| GET | `/api/drives/{id}` | Get drive |
| GET | `/api/drives/{driveId}/eligibility/{studentId}` | Check eligibility |
| POST | `/api/drives/{driveId}/applications?studentId=` | Submit application |
| GET | `/api/students/{studentId}/applications` | List applications |
| GET | `/api/applications/{id}` | Get application |
| PATCH | `/api/applications/{id}/status` | Update status |
| POST | `/api/chat` | Advisory chatbot |

---

## Design Patterns Used

### 1. Strategy — `EligibilityPolicy`
- **Interface**: [`EligibilityPolicy`](src/main/java/com/careerconnect/policy/EligibilityPolicy.java)
- **Implementation**: [`CompositeEligibilityPolicy`](src/main/java/com/careerconnect/policy/CompositeEligibilityPolicy.java)
- **Why**: Encapsulates the eligibility decision as a swappable algorithm. Adding a new criterion (e.g., attendance %) requires only a new policy implementation — no changes to `ApplicationService`.

### 2. Adapter — `ChatClient` / `OllamaChatClient`
- **Interface**: [`ChatClient`](src/main/java/com/careerconnect/chat/ChatClient.java) (project-owned, no Spring AI types)
- **Adapter**: [`OllamaChatClient`](src/main/java/com/careerconnect/chat/OllamaChatClient.java) — the **only** class that imports `org.springframework.ai.*`
- **Why**: Isolates the LLM vendor. Switching from Ollama to OpenAI or any other provider requires changing only `OllamaChatClient` and its config — `CareerAssistantService` and all controllers are unaffected (both depend only on the `ChatClient` interface).

### 3. Repository — `*Repository` interfaces + `InMemory*` implementations
- **Interfaces**: [`StudentRepository`](src/main/java/com/careerconnect/repository/StudentRepository.java), etc.
- **Implementations**: [`InMemoryStudentRepository`](src/main/java/com/careerconnect/repository/impl/InMemoryStudentRepository.java), etc.
- **Why**: Services depend only on interfaces. Replacing in-memory with a JPA-backed implementation requires no service changes.

---

## Known Limitations

- **Data is lost on restart** — in-memory storage only (as per spec).
- **No authentication** — out of scope for this capstone.
- **Chatbot intent routing is keyword-based** — a production system would use intent classification.
- **No rate limiting on `/api/chat`** — Ollama calls are synchronous and blocking.
- **T-14 to T-17 require Ollama running** — chatbot returns 503 when Ollama is unavailable (by design).

---

## Future Work

- Replace `ConcurrentHashMap` with PostgreSQL (Spring Data JPA)
- Add Spring Security JWT for student/recruiter roles
- Replace keyword intent routing with a classifier
- Add async Ollama calls with a circuit breaker (Resilience4j)
- Docker Compose for app + Ollama deployment
