# Screenshots — Section 10.3 Required Evidence

This folder contains the 4 mandatory screenshots required by PDF §10.3.

| File | What to show |
|---|---|
| `successful-application.png` | Terminal showing `201 Created` + JSON body from `POST /api/drives/{id}/applications` |
| `duplicate-application.png` | Terminal showing `409 Conflict` + `"code":"DUPLICATE_APPLICATION"` error JSON |
| `chatbot-response.png` | Terminal showing `200 OK` + AI-generated answer from `/api/chat` |
| `ollama-unavailable.png` | Terminal showing `503 Service Unavailable` when Ollama is not running |

## How to regenerate

1. Start the backend: `mvn spring-boot:run`
2. Run `.\test_applications.ps1` → grab screenshots 1 and 2
3. Run `.\interactive_chat.ps1` and ask a question → grab screenshot 3
4. Stop Ollama, run `.\test_chatbot.ps1` → grab screenshot 4
