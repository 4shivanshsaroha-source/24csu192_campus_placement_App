package com.careerconnect.chat;

/**
 * Simple {role, content} value record used in our ChatClient contract.
 * Role is one of: "system", "user", "assistant".
 * No Spring AI or Ollama types appear here.
 */
public record ChatMessage(String role, String content) {

    public static ChatMessage system(String content) {
        return new ChatMessage("system", content);
    }

    public static ChatMessage user(String content) {
        return new ChatMessage("user", content);
    }

    public static ChatMessage assistant(String content) {
        return new ChatMessage("assistant", content);
    }
}
