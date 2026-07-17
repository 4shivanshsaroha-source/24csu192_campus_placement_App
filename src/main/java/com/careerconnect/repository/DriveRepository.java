package com.careerconnect.repository;

import com.careerconnect.domain.entity.PlacementDrive;
import com.careerconnect.domain.enums.DriveStatus;

import java.util.List;
import java.util.Optional;

public interface DriveRepository {
    PlacementDrive save(PlacementDrive drive);
    Optional<PlacementDrive> findById(String id);
    List<PlacementDrive> findAll();
    boolean existsById(String id);
    List<PlacementDrive> findByCompanyId(String companyId);
    List<PlacementDrive> findByStatus(DriveStatus status);
}
