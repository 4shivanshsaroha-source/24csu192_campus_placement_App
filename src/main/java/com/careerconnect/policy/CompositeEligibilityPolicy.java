package com.careerconnect.policy;

import com.careerconnect.domain.entity.PlacementDrive;
import com.careerconnect.domain.entity.Student;
import com.careerconnect.domain.valueobject.EligibilityResult;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Composite implementation of EligibilityPolicy.
 * Runs all five eligibility checks, accumulates human-readable failure reasons,
 * and returns eligible=true only when every check passes.
 *
 * Checks (order matches assignment spec):
 *  1. CGPA >= minCgpa
 *  2. activeBacklogs <= maxBacklogs
 *  3. programme in allowedProgrammes (if the set is non-empty)
 *  4. graduationYear >= minGraduationYear
 *  5. student possesses all required skills
 */
@Component
public class CompositeEligibilityPolicy implements EligibilityPolicy {

    @Override
    public EligibilityResult evaluate(Student student, PlacementDrive drive) {
        List<String> reasons = new ArrayList<>();

        // 1. CGPA
        if (student.getCgpa() < drive.getMinCgpa()) {
            reasons.add(String.format(
                    "Minimum CGPA required: %.1f; current CGPA: %.1f",
                    drive.getMinCgpa(), student.getCgpa()));
        }

        // 2. Backlogs
        if (student.getActiveBacklogs() > drive.getMaxBacklogs()) {
            reasons.add(String.format(
                    "Maximum active backlogs allowed: %d; current active backlogs: %d",
                    drive.getMaxBacklogs(), student.getActiveBacklogs()));
        }

        // 3. Programme restriction (empty set = all programmes allowed)
        Set<String> allowedProgrammes = drive.getAllowedProgrammes();
        if (!allowedProgrammes.isEmpty()
                && !allowedProgrammes.contains(student.getProgramme())) {
            reasons.add(String.format(
                    "Programme '%s' is not in the allowed list for this drive: %s",
                    student.getProgramme(), allowedProgrammes));
        }

        // 4. Graduation year
        if (student.getGraduationYear() < drive.getMinGraduationYear()) {
            reasons.add(String.format(
                    "Minimum graduation year required: %d; student graduation year: %d",
                    drive.getMinGraduationYear(), student.getGraduationYear()));
        }

        // 5. Required skills
        Set<String> requiredSkills = drive.getRequiredSkills();
        if (!requiredSkills.isEmpty()) {
            List<String> missingSkills = requiredSkills.stream()
                    .filter(skill -> !student.getSkills().contains(skill))
                    .sorted()
                    .toList();
            if (!missingSkills.isEmpty()) {
                reasons.add(String.format(
                        "Missing required skills: %s", missingSkills));
            }
        }

        return reasons.isEmpty()
                ? EligibilityResult.eligible()
                : EligibilityResult.ineligible(reasons);
    }
}
