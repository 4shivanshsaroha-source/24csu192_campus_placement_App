package com.careerconnect.service;

import com.careerconnect.domain.entity.PlacementDrive;
import com.careerconnect.domain.enums.DriveStatus;
import com.careerconnect.exception.ResourceNotFoundException;
import com.careerconnect.repository.CompanyRepository;
import com.careerconnect.repository.DriveRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class DriveService {

    private final DriveRepository driveRepository;
    private final CompanyRepository companyRepository;

    public DriveService(DriveRepository driveRepository,
                        CompanyRepository companyRepository) {
        this.driveRepository = driveRepository;
        this.companyRepository = companyRepository;
    }

    public PlacementDrive createDrive(String companyId, String role, String location,
                                      double packageAmount, LocalDate deadline,
                                      Set<String> requiredSkills, double minCgpa,
                                      int maxBacklogs, Set<String> allowedProgrammes,
                                      int minGraduationYear) {
        if (!companyRepository.existsById(companyId)) {
            throw new ResourceNotFoundException("Company", companyId);
        }
        PlacementDrive drive = new PlacementDrive(companyId, role, location, packageAmount,
                deadline, requiredSkills, minCgpa, maxBacklogs, allowedProgrammes, minGraduationYear);
        return driveRepository.save(drive);
    }

    public PlacementDrive getDrive(String id) {
        return driveRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("PlacementDrive", id));
    }

    /**
     * List drives with optional filters.
     * All filters are applied in conjunction (AND).
     */
    public List<PlacementDrive> listDrives(String companyId, String role,
                                           String status, String location) {
        List<PlacementDrive> drives = driveRepository.findAll();

        if (companyId != null && !companyId.isBlank()) {
            drives = drives.stream()
                    .filter(d -> d.getCompanyId().equals(companyId))
                    .collect(Collectors.toList());
        }
        if (role != null && !role.isBlank()) {
            String roleLower = role.toLowerCase();
            drives = drives.stream()
                    .filter(d -> d.getRole().toLowerCase().contains(roleLower))
                    .collect(Collectors.toList());
        }
        if (status != null && !status.isBlank()) {
            DriveStatus statusEnum = DriveStatus.valueOf(status.toUpperCase());
            drives = drives.stream()
                    .filter(d -> d.getStatus() == statusEnum)
                    .collect(Collectors.toList());
        }
        if (location != null && !location.isBlank()) {
            String locationLower = location.toLowerCase();
            drives = drives.stream()
                    .filter(d -> d.getLocation().toLowerCase().contains(locationLower))
                    .collect(Collectors.toList());
        }
        return drives;
    }

}
