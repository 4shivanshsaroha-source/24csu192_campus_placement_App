package com.careerconnect.dto.response;

import com.careerconnect.domain.entity.Student;

import java.util.Set;

public class StudentResponse {
    private String id;
    private String name;
    private String email;
    private String programme;
    private int graduationYear;
    private double cgpa;
    private int activeBacklogs;
    private Set<String> skills;

    public static StudentResponse from(Student student) {
        StudentResponse r = new StudentResponse();
        r.id = student.getId();
        r.name = student.getName();
        r.email = student.getEmail();
        r.programme = student.getProgramme();
        r.graduationYear = student.getGraduationYear();
        r.cgpa = student.getCgpa();
        r.activeBacklogs = student.getActiveBacklogs();
        r.skills = student.getSkills();
        return r;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getProgramme() { return programme; }
    public int getGraduationYear() { return graduationYear; }
    public double getCgpa() { return cgpa; }
    public int getActiveBacklogs() { return activeBacklogs; }
    public Set<String> getSkills() { return skills; }
}
