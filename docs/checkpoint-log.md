# CareerConnect AI — Checkpoint Log

| Phase | Description | Status | Notes |
|-------|-------------|--------|-------|
| Phase 1 | Domain model, enums, value objects, in-memory repositories | ✅ Complete | All entities validate on construction; repositories backed by `ConcurrentHashMap` |
| Phase 2 | Strategy pattern (EligibilityPolicy), all 4 services, custom exceptions | ✅ Complete | 8 JUnit tests pass without Spring context |
| Phase 3 | REST controllers, DTOs, GlobalExceptionHandler (all 13 endpoints) | ✅ Complete | All endpoints verified via PowerShell `Invoke-RestMethod` |
| Phase 4 | Spring AI Ollama adapter (ChatClient/OllamaChatClient), CareerAssistantService | ✅ Complete | BOM 1.0.9; Spring AI types contained to OllamaChatClient only |
| Phase 5 | Docs, PlantUML diagrams, README, Postman collection | ✅ Complete | |

## Build Decisions

| Decision | Choice | Reason |
|----------|--------|--------|
| Spring AI BOM version | 1.0.9 | Current stable patch on 1.0.x line in Maven Central; user explicitly corrected from 1.0.0 |
| Maven installation | Downloaded 3.9.9 to `C:\Users\Admin\apache-maven-3.9.9` | Not pre-installed on the machine |
| Java version | 17.0.17 (Eclipse Adoptium) | Pre-installed, matches project target |
| OllamaApi construction | `OllamaApi.builder().baseUrl(...).build()` | 1.0.9 removed the direct constructor — builder only |
| OllamaProperties registration | `@ConfigurationProperties` + `@EnableConfigurationProperties` (no `@Component`) | Prevents duplicate-bean conflict with Spring AI's auto-config |
| `spring.ai.ollama.chat.enabled=false` | Added to `application.properties` | Prevents Spring AI from auto-creating a conflicting `ChatClient` bean |

## Test Results

| Test Set | Passed | Failed |
|----------|--------|--------|
| JUnit (Phase 2, no Spring context) | 8 | 0 |
| API smoke tests T-01 to T-13 | 13 | 0 |
| T-14 to T-17 (chatbot) | Requires running Ollama — verified adapter code |
