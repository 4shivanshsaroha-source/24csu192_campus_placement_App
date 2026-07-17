# API Contract — CareerConnect AI

All endpoints are prefixed with `/api`. Default port: `8080`.
Content-Type: `application/json` for all requests and responses.

---

## Error Body Shape (all 4xx / 5xx)

```json
{
  "timestamp": "2026-07-15T14:35:00.000Z",
  "status": 409,
  "code": "DUPLICATE_APPLICATION",
  "message": "Student 'STU-001' has already applied to drive 'DRV-101'",
  "path": "/api/drives/DRV-101/applications"
}
```

---

## Students

### POST /api/students
Create a new student.

**Request**
```json
{
  "name": "Alice Sharma",
  "email": "alice@example.com",
  "programme": "B.Tech",
  "graduationYear": 2025,
  "cgpa": 8.5,
  "activeBacklogs": 0,
  "skills": ["Java", "Spring", "SQL"]
}
```
**Responses:** `201 Created` (StudentResponse), `400 Bad Request` (validation), `409 Conflict` (duplicate email)

---

### GET /api/students/{studentId}
**Responses:** `200 OK` (StudentResponse), `404 Not Found`

---

### PUT /api/students/{studentId}
Update mutable student fields (email is immutable).

**Request** — same shape as POST minus `email`.
**Responses:** `200 OK`, `400`, `404`

---

## Companies

### POST /api/companies
```json
{ "name": "TechCorp", "sector": "Technology", "description": "Leading tech firm" }
```
**Responses:** `201`, `400`, `409`

---

### GET /api/companies/{companyId}
**Responses:** `200`, `404`

---

## Drives

### POST /api/drives
```json
{
  "companyId": "<uuid>",
  "role": "Software Engineer",
  "location": "Bangalore",
  "packageAmount": 12.0,
  "deadline": "2026-09-30",
  "requiredSkills": ["Java", "Spring"],
  "minCgpa": 7.5,
  "maxBacklogs": 1,
  "allowedProgrammes": [],
  "minGraduationYear": 2024
}
```
**Responses:** `201`, `400`, `404` (company not found)

---

### GET /api/drives
Optional query params: `companyId`, `role`, `status` (`OPEN`/`CLOSED`), `location`

**Response:** `200` — array of DriveResponse

---

### GET /api/drives/{driveId}
**Responses:** `200`, `404`

---

### GET /api/drives/{driveId}/eligibility/{studentId}
```json
{
  "studentId": "...",
  "driveId": "...",
  "eligible": false,
  "reasons": [
    "Minimum CGPA required: 7.5; current CGPA: 6.0",
    "Missing required skills: [Spring]"
  ]
}
```
**Responses:** `200`, `404`

---

## Applications

### POST /api/drives/{driveId}/applications?studentId={studentId}
Submit a new application.

**Responses:** `201` (ApplicationResponse), `400` (ineligible / deadline passed), `404`, `409` (duplicate)

---

### GET /api/students/{studentId}/applications
**Response:** `200` — array of ApplicationResponse

---

### GET /api/applications/{applicationId}
**Responses:** `200`, `404`

---

### PATCH /api/applications/{applicationId}/status
```json
{ "status": "UNDER_REVIEW" }
```
Allowed transitions:
- `SUBMITTED` → `UNDER_REVIEW`, `REJECTED`, `WITHDRAWN`
- `UNDER_REVIEW` → `SHORTLISTED`, `REJECTED`, `WITHDRAWN`
- `SHORTLISTED` → `SELECTED`, `REJECTED`, `WITHDRAWN`
- Terminal: `SELECTED`, `REJECTED`, `WITHDRAWN`

**Responses:** `200`, `400`, `404`, `409` (invalid transition)

---

## Chat (Advisory)

### POST /api/chat
```json
{
  "studentId": "<uuid>",
  "driveId": "<uuid>",
  "message": "Am I eligible for this drive?"
}
```
`driveId` is optional depending on the question type.

**Response (200)**
```json
{
  "answer": "Based on the system's eligibility check, you are not eligible...",
  "model": "llama3",
  "advisory": true
}
```
**Response (503)** — Ollama unavailable, same error body shape as above.

**Intent routing** (keyword-based):
- `driveId` present + "eligib" → `explainEligibility`
- `driveId` present + "prepar" → `preparationGuidance`
- "profile" or "summary" → `summarizeProfile`
- default → `answerFaq`
