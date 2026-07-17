package com.careerconnect.chat;

import com.careerconnect.config.OllamaProperties;
import com.careerconnect.exception.ChatServiceUnavailableException;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.ai.ollama.api.OllamaOptions;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Adapter — the ONLY class in the project allowed to import org.springframework.ai.*.
 *
 * It implements the project's own com.careerconnect.chat.ChatClient interface and
 * translates between that interface and Spring AI's OllamaChatModel.  No other class
 * (service, controller, or repository) may reference Spring AI types.
 *
 * Spring AI naming collision note:
 *   Spring AI ships org.springframework.ai.chat.client.ChatClient.
 *   This class implements com.careerconnect.chat.ChatClient — a completely different type.
 *   Spring AI's type never appears in this file's own method signatures.
 */
@Component
public class OllamaChatClient implements ChatClient {

    private final OllamaChatModel chatModel;
    private final String modelName;

    public OllamaChatClient(OllamaProperties props) {
        // NFR-08: Wire connect + read timeouts from OllamaProperties so Ollama HTTP calls
        // always fail fast instead of blocking indefinitely.
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(props.getConnectTimeoutSeconds()));
        requestFactory.setReadTimeout(Duration.ofSeconds(props.getReadTimeoutSeconds()));

        RestClient.Builder restClientBuilder = RestClient.builder()
                .requestFactory(requestFactory);

        // Use the 4-arg OllamaApi builder to pass our custom RestClient.Builder
        // which carries the connect/read timeouts from OllamaProperties (NFR-08).
        OllamaApi ollamaApi = OllamaApi.builder()
                .baseUrl(props.getBaseUrl())
                .restClientBuilder(restClientBuilder)
                .build();

        OllamaOptions options = OllamaOptions.builder()
                .model(props.getModel())
                .build();

        this.chatModel = OllamaChatModel.builder()
                .ollamaApi(ollamaApi)
                .defaultOptions(options)
                .build();

        this.modelName = props.getModel();
    }

    /**
     * Translates our project's ChatMessage list into a Spring AI Prompt,
     * calls OllamaChatModel, and returns the plain-text response.
     *
     * @throws ChatServiceUnavailableException on timeout, connection failure,
     *         or empty/null response — Spring AI's raw exceptions do not escape this class.
     */
    @Override
    public String generateResponse(List<ChatMessage> messages) {
        try {
            List<Message> springAiMessages = messages.stream()
                    .map(this::toSpringAiMessage)
                    .collect(Collectors.toList());

            Prompt prompt = new Prompt(springAiMessages);
            var response = chatModel.call(prompt);

            if (response == null
                    || response.getResult() == null
                    || response.getResult().getOutput() == null
                    || response.getResult().getOutput().getText() == null
                    || response.getResult().getOutput().getText().isBlank()) {
                throw new ChatServiceUnavailableException(
                        "Ollama returned an empty or null response");
            }

            return response.getResult().getOutput().getText().trim();

        } catch (ChatServiceUnavailableException ex) {
            throw ex;   // already wrapped — re-throw as-is
        } catch (Exception ex) {
            // Catch ALL Spring AI / HTTP exceptions so no Spring AI type escapes the adapter
            throw new ChatServiceUnavailableException(
                    "Ollama service unavailable: " + ex.getMessage(), ex);
        }
    }

    // ---- private translation helpers ----

    private Message toSpringAiMessage(ChatMessage msg) {
        return switch (msg.role()) {
            case "system"    -> new SystemMessage(msg.content());
            case "assistant" -> new AssistantMessage(msg.content());
            default          -> new UserMessage(msg.content());   // "user" and unknown roles
        };
    }

    /** Expose the model name for the ChatResponse DTO (required by ChatClient interface). */
    @Override
    public String getModelName() {
        return modelName;
    }
}
