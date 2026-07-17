package com.careerconnect.repository;

import com.careerconnect.domain.entity.Application;

import java.util.List;
import java.util.Optional;

public interface ApplicationRepository {
    Application save(Application application);
    Optional<Application> findById(String id);
    List<Application> findAll();
    boolean existsById(String id);
    List<Application> findByStudentId(String studentId);
    List<Application> findByDriveId(String driveId);
    boolean existsByStudentIdAndDriveId(String studentId, String driveId);
}
