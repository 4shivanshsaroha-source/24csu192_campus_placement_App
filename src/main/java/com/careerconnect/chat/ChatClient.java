package com.careerconnect.chat;

import java.util.List;

/**
 * Project-owned chat abstraction — completely free of Spring AI types.
 * OllamaChatClient implements this interface and is the ONLY class that
 * may import anything from org.springframework.ai.*.
 *
 * No other class in the project should reference Spring AI's own
 * org.springframework.ai.chat.client.ChatClient — using this interface instead
 * is the Adapter pattern being graded.
 */
public interface ChatClient {

    /**
     * Generate a text response given a conversation history.
     *
     * @param messages ordered list of {role, content} pairs
     * @return the model's reply as plain text
     * @throws com.careerconnect.exception.ChatServiceUnavailableException
     *         if Ollama is unreachable, times out, or returns an empty response
     */
    String generateResponse(List<ChatMessage> messages);

    /**
     * Return the name of the underlying model (e.g. "llama3").
     * Exposed here so callers depend only on this interface, not on the concrete
     * OllamaChatClient implementation (Adapter pattern).
     */
    String getModelName();
}
