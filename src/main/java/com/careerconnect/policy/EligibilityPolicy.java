package com.careerconnect.policy;

import com.careerconnect.domain.entity.PlacementDrive;
import com.careerconnect.domain.entity.Student;
import com.careerconnect.domain.valueobject.EligibilityResult;

/**
 * Strategy interface — each implementation represents one eligibility rule.
 * CompositeEligibilityPolicy aggregates multiple strategies into one decision.
 */
public interface EligibilityPolicy {
    EligibilityResult evaluate(Student student, PlacementDrive drive);
}
