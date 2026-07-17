package com.careerconnect.repository;

import com.careerconnect.domain.entity.Student;

import java.util.List;
import java.util.Optional;

public interface StudentRepository {
    Student save(Student student);
    Optional<Student> findById(String id);
    List<Student> findAll();
    boolean existsById(String id);
    boolean existsByEmail(String email);
    void deleteById(String id);
}
