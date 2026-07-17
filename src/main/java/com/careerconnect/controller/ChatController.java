package com.careerconnect.controller;

import com.careerconnect.chat.ChatClient;
import com.careerconnect.dto.request.ChatRequest;
import com.careerconnect.dto.response.ChatResponse;
import com.careerconnect.service.CareerAssistantService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Real ChatController wired to CareerAssistantService (Phase 4).
 * ChatServiceUnavailableException is mapped → 503 by GlobalExceptionHandler.
 * All non-chat endpoints remain unaffected if Ollama is down.
 */
@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final CareerAssistantService careerAssistantService;
    private final ChatClient chatClient;  // interface — no concrete Spring AI types here

    public ChatController(CareerAssistantService careerAssistantService,
                          ChatClient chatClient) {
        this.careerAssistantService = careerAssistantService;
        this.chatClient = chatClient;
    }

    /**
     * POST /api/chat
     * Request:  { studentId, driveId? (optional), message }
     * Response: { answer, model, advisory: true }
     * 503 when Ollama is down (via ChatServiceUnavailableException → GlobalExceptionHandler)
     *
     * Intent routing (simple keyword-based, advisory only):
     *  - "eligibility" keyword + driveId present → explainEligibility
     *  - "preparation" or "prepare" keyword + driveId present → preparationGuidance
     *  - "profile" or "summary" keyword → summarizeProfile
     *  - default → answerFaq
     */
    @PostMapping
    public ResponseEntity<ChatResponse> chat(@Valid @RequestBody ChatRequest request) {
        String message = request.getMessage().toLowerCase();
        String answer;

        if (request.getDriveId() != null && !request.getDriveId().isBlank()
                && (message.contains("eligib"))) {
            answer = careerAssistantService.explainEligibility(
                    request.getStudentId(), request.getDriveId());

        } else if (request.getDriveId() != null && !request.getDriveId().isBlank()
                && (message.contains("prepar"))) {
            answer = careerAssistantService.preparationGuidance(
                    request.getStudentId(), request.getDriveId());

        } else if (message.contains("profile") || message.contains("summary")) {
            answer = careerAssistantService.summarizeProfile(request.getStudentId());

        } else {
            // FAQ — pass the original (un-lowercased) message
            answer = careerAssistantService.answerFaq(request.getMessage());
        }

        return ResponseEntity.ok(
                ChatResponse.of(answer, chatClient.getModelName()));
    }
}
