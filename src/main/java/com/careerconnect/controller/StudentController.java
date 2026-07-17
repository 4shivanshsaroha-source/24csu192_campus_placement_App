package com.careerconnect.controller;

import com.careerconnect.dto.request.CreateStudentRequest;
import com.careerconnect.dto.request.UpdateStudentRequest;
import com.careerconnect.dto.response.StudentResponse;
import com.careerconnect.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    /**
     * POST /api/students  → 201
     */
    @PostMapping
    public ResponseEntity<StudentResponse> createStudent(
            @Valid @RequestBody CreateStudentRequest request) {
        var student = studentService.createStudent(
                request.getName(), request.getEmail(), request.getProgramme(),
                request.getGraduationYear(), request.getCgpa(),
                request.getActiveBacklogs(), request.getSkills());
        return ResponseEntity.status(HttpStatus.CREATED).body(StudentResponse.from(student));
    }

    /**
     * GET /api/students/{studentId}  → 200 / 404
     */
    @GetMapping("/{studentId}")
    public ResponseEntity<StudentResponse> getStudent(@PathVariable String studentId) {
        return ResponseEntity.ok(StudentResponse.from(studentService.getStudent(studentId)));
    }

    /**
     * PUT /api/students/{studentId}  → 200 / 400 / 404
     */
    @PutMapping("/{studentId}")
    public ResponseEntity<StudentResponse> updateStudent(
            @PathVariable String studentId,
            @Valid @RequestBody UpdateStudentRequest request) {
        var student = studentService.updateStudent(studentId,
                request.getName(), request.getProgramme(),
                request.getGraduationYear(), request.getCgpa(),
                request.getActiveBacklogs(), request.getSkills());
        return ResponseEntity.ok(StudentResponse.from(student));
    }
}
