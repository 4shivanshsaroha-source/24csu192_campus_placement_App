package com.careerconnect.service;

import com.careerconnect.domain.entity.Student;
import com.careerconnect.exception.DuplicateResourceException;
import com.careerconnect.exception.ResourceNotFoundException;
import com.careerconnect.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public Student createStudent(String name, String email, String programme,
                                 int graduationYear, double cgpa,
                                 int activeBacklogs, Set<String> skills) {
        if (studentRepository.existsByEmail(email)) {
            throw new DuplicateResourceException(
                    "A student with email '" + email + "' already exists");
        }
        Student student = new Student(name, email, programme, graduationYear,
                cgpa, activeBacklogs, skills);
        return studentRepository.save(student);
    }

    public Student getStudent(String id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student", id));
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public Student updateStudent(String id, String name, String programme,
                                 int graduationYear, double cgpa,
                                 int activeBacklogs, Set<String> skills) {
        Student student = getStudent(id);
        student.updateProfile(name, programme, graduationYear, cgpa, activeBacklogs, skills);
        return studentRepository.save(student);
    }
}
