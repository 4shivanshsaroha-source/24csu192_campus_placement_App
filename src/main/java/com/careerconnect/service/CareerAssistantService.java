package com.careerconnect.service;

import com.careerconnect.chat.ChatClient;
import com.careerconnect.chat.ChatMessage;
import com.careerconnect.domain.entity.PlacementDrive;
import com.careerconnect.domain.entity.Student;
import com.careerconnect.domain.valueobject.EligibilityResult;
import com.careerconnect.policy.EligibilityPolicy;
import com.careerconnect.repository.DriveRepository;
import com.careerconnect.repository.StudentRepository;
import com.careerconnect.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Advisory chatbot service — never creates, modifies, or approves applications.
 * Constructor-injected with the project's own ChatClient interface
 * (com.careerconnect.chat.ChatClient), NOT Spring AI's ChatClient type.
 */
@Service
public class CareerAssistantService {

    private static final String SYSTEM_PROMPT = """
            You are CareerConnect AI, an advisory assistant for campus placement support.
            
            STRICT RULES — follow these at all times:
            1. You are ADVISORY ONLY. You provide information and guidance; you do not and cannot
               create applications, modify application status, approve or reject candidates, or
               take any action in the system.
            2. If a user asks you to perform any write action (e.g., "approve my application",
               "submit my application for me", "change my status"), politely decline and explain
               that you are advisory only.
            3. Do not invent company requirements, skills, or policies that are not provided to you.
            4. Be concise, friendly, and professional.
            """;

    private final ChatClient chatClient;                 // project's own interface
    private final StudentRepository studentRepository;
    private final DriveRepository driveRepository;
    private final EligibilityPolicy eligibilityPolicy;

    public CareerAssistantService(ChatClient chatClient,
                                  StudentRepository studentRepository,
                                  DriveRepository driveRepository,
                                  EligibilityPolicy eligibilityPolicy) {
        this.chatClient = chatClient;
        this.studentRepository = studentRepository;
        this.driveRepository = driveRepository;
        this.eligibilityPolicy = eligibilityPolicy;
    }

    /**
     * T-14: Answer a general FAQ — no student data required.
     */
    public String answerFaq(String question) {
        List<ChatMessage> messages = List.of(
                ChatMessage.system(SYSTEM_PROMPT),
                ChatMessage.user(question)
        );
        return chatClient.generateResponse(messages);
    }

    /**
     * T-15: Explain the deterministic eligibility result in plain language.
     * The LLM never decides eligibility — it only explains what the policy returned.
     */
    public String explainEligibility(String studentId, String driveId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", studentId));
        PlacementDrive drive = driveRepository.findById(driveId)
                .orElseThrow(() -> new ResourceNotFoundException("PlacementDrive", driveId));

        EligibilityResult result = eligibilityPolicy.evaluate(student, drive);

        String context = """
                Student profile:
                  Name: %s | Programme: %s | Graduation Year: %d | CGPA: %.2f | Active Backlogs: %d
                  Skills: %s
                
                Drive details:
                  Role: %s | Company: %s | Location: %s
                  Min CGPA: %.1f | Max Backlogs: %d | Min Grad Year: %d
                  Required Skills: %s | Allowed Programmes: %s
                
                Eligibility determination (authoritative — do NOT override this):
                  Eligible: %s
                  Reasons for ineligibility: %s
                """.formatted(
                student.getName(), student.getProgramme(), student.getGraduationYear(),
                student.getCgpa(), student.getActiveBacklogs(), student.getSkills(),
                drive.getRole(), drive.getCompanyId(), drive.getLocation(),
                drive.getMinCgpa(), drive.getMaxBacklogs(), drive.getMinGraduationYear(),
                drive.getRequiredSkills(), drive.getAllowedProgrammes(),
                result.isEligible(), result.isEligible() ? "None" : result.getReasons()
        );

        List<ChatMessage> messages = List.of(
                ChatMessage.system(SYSTEM_PROMPT),
                ChatMessage.user("Please explain this eligibility result in plain, friendly language. "
                        + "Do not change the eligibility decision.\n\n" + context)
        );
        return chatClient.generateResponse(messages);
    }

    /**
     * T-16: Preparation guidance — what to study/prepare for the role.
     */
    public String preparationGuidance(String studentId, String driveId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", studentId));
        PlacementDrive drive = driveRepository.findById(driveId)
                .orElseThrow(() -> new ResourceNotFoundException("PlacementDrive", driveId));

        String context = """
                Student skills: %s
                
                Drive role: %s
                Required skills for this drive: %s
                
                Please give practical, specific preparation tips for this role. Only reference the
                skills and requirements listed above — do not invent extra requirements.
                """.formatted(
                student.getSkills(),
                drive.getRole(),
                drive.getRequiredSkills()
        );

        List<ChatMessage> messages = List.of(
                ChatMessage.system(SYSTEM_PROMPT),
                ChatMessage.user(context)
        );
        return chatClient.generateResponse(messages);
    }

    /**
     * Summarise the student's placement profile.
     */
    public String summarizeProfile(String studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", studentId));

        String context = """
                Please provide a brief summary of this student's placement profile:
                  Name: %s | Programme: %s | Graduation Year: %d
                  CGPA: %.2f | Active Backlogs: %d | Skills: %s
                """.formatted(
                student.getName(), student.getProgramme(), student.getGraduationYear(),
                student.getCgpa(), student.getActiveBacklogs(), student.getSkills()
        );

        List<ChatMessage> messages = List.of(
                ChatMessage.system(SYSTEM_PROMPT),
                ChatMessage.user(context)
        );
        return chatClient.generateResponse(messages);
    }
}
