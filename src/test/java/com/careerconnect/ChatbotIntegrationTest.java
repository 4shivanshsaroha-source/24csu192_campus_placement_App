package com.careerconnect;

import com.careerconnect.chat.ChatMessage;
import com.careerconnect.chat.OllamaChatClient;
import com.careerconnect.config.OllamaProperties;
import com.careerconnect.domain.entity.Company;
import com.careerconnect.domain.entity.PlacementDrive;
import com.careerconnect.domain.entity.Student;
import com.careerconnect.exception.ChatServiceUnavailableException;
import com.careerconnect.repository.CompanyRepository;
import com.careerconnect.repository.DriveRepository;
import com.careerconnect.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
public class ChatbotIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TestChatClient testChatClient;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private DriveRepository driveRepository;

    private Student student;
    private PlacementDrive drive;

    // Custom test double configuration to avoid Mockito bytecode manipulation limitations on Java 21
    @TestConfiguration
    static class TestConfig {
        @Bean
        @Primary
        public TestChatClient testChatClient() {
            return new TestChatClient(new OllamaProperties());
        }
    }

    public static class TestChatClient extends OllamaChatClient {
        private String answer = "Default mock reply";
        private RuntimeException exception = null;

        public TestChatClient(OllamaProperties props) {
            super(props);
        }

        public void setAnswer(String answer) {
            this.answer = answer;
            this.exception = null;
        }

        public void setException(RuntimeException exception) {
            this.exception = exception;
        }

        @Override
        public String generateResponse(List<ChatMessage> messages) {
            if (exception != null) {
                throw exception;
            }
            return answer;
        }

        @Override
        public String getModelName() {
            return "llama3";
        }
    }

    @BeforeEach
    void setUp() {
        // Reset the test chat client
        testChatClient.setAnswer("Default mock reply");

        // Seed a company
        Company company = new Company("TestCorp", "Engineering", "Test Description");
        companyRepository.save(company);

        // Seed a student
        student = new Student("John Doe", "john.doe@example.com", "B.Tech", 2025, 8.2, 0, Set.of("Java", "Spring"));
        studentRepository.save(student);

        // Seed a placement drive
        drive = new PlacementDrive(company.getId(), "Software Dev", "Remote", 10.0, LocalDate.now().plusDays(10), Set.of("Java"), 7.0, 0, Set.of("B.Tech"), 2025);
        driveRepository.save(drive);
    }

    @Test
    @DisplayName("T-14: Chatbot FAQ returns mock response successfully")
    void chatbotFaqSuccess() throws Exception {
        testChatClient.setAnswer("FAQ mock reply from Ollama");

        String requestBody = """
                {
                    "studentId": "%s",
                    "message": "What is the placement process?"
                }
                """.formatted(student.getId());

        mockMvc.perform(post("/api/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.answer", is("FAQ mock reply from Ollama")))
                .andExpect(jsonPath("$.model", is("llama3")))
                .andExpect(jsonPath("$.advisory", is(true)));
    }

    @Test
    @DisplayName("T-15: Chatbot Eligibility request explains eligibility status")
    void chatbotEligibilitySuccess() throws Exception {
        testChatClient.setAnswer("Eligibility mock explanation from Ollama");

        String requestBody = """
                {
                    "studentId": "%s",
                    "driveId": "%s",
                    "message": "Am I eligible for this drive?"
                }
                """.formatted(student.getId(), drive.getId());

        mockMvc.perform(post("/api/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.answer", is("Eligibility mock explanation from Ollama")))
                .andExpect(jsonPath("$.model", is("llama3")))
                .andExpect(jsonPath("$.advisory", is(true)));
    }

    @Test
    @DisplayName("T-16: Chatbot Preparation request provides study tips")
    void chatbotPreparationSuccess() throws Exception {
        testChatClient.setAnswer("Preparation mock guidance from Ollama");

        String requestBody = """
                {
                    "studentId": "%s",
                    "driveId": "%s",
                    "message": "How should I prepare for this role?"
                }
                """.formatted(student.getId(), drive.getId());

        mockMvc.perform(post("/api/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.answer", is("Preparation mock guidance from Ollama")))
                .andExpect(jsonPath("$.model", is("llama3")))
                .andExpect(jsonPath("$.advisory", is(true)));
    }

    @Test
    @DisplayName("Chatbot profile summary returns profile overview")
    void chatbotProfileSuccess() throws Exception {
        testChatClient.setAnswer("Profile summary mock overview from Ollama");

        String requestBody = """
                {
                    "studentId": "%s",
                    "message": "Give me a summary of my profile"
                }
                """.formatted(student.getId());

        mockMvc.perform(post("/api/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.answer", is("Profile summary mock overview from Ollama")))
                .andExpect(jsonPath("$.model", is("llama3")))
                .andExpect(jsonPath("$.advisory", is(true)));
    }

    @Test
    @DisplayName("T-17: Chatbot returns 503 when Ollama is unavailable")
    void chatbotOllamaUnavailableReturns503() throws Exception {
        testChatClient.setException(new ChatServiceUnavailableException("Ollama service unavailable: connection refused"));

        String requestBody = """
                {
                    "studentId": "%s",
                    "message": "What is the placement process?"
                }
                """.formatted(student.getId());

        mockMvc.perform(post("/api/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status", is(503)))
                .andExpect(jsonPath("$.code", is("CHAT_SERVICE_UNAVAILABLE")))
                .andExpect(jsonPath("$.message", containsString("connection refused")))
                .andExpect(jsonPath("$.path", is("/api/chat")));
    }
}
