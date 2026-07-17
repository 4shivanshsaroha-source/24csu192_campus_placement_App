package com.careerconnect.domain.valueobject;

import java.util.Collections;
import java.util.List;

/**
 * Immutable value object returned by EligibilityPolicy.
 * eligible=true only when reasons list is empty.
 */
public final class EligibilityResult {

    private final boolean eligible;
    private final List<String> reasons;

    private EligibilityResult(boolean eligible, List<String> reasons) {
        this.eligible = eligible;
        this.reasons = Collections.unmodifiableList(reasons);
    }

    /** Factory: eligible, no reasons. */
    public static EligibilityResult eligible() {
        return new EligibilityResult(true, List.of());
    }

    /** Factory: ineligible with one or more human-readable reasons. */
    public static EligibilityResult ineligible(List<String> reasons) {
        if (reasons == null || reasons.isEmpty()) {
            throw new IllegalArgumentException("Ineligible result must contain at least one reason");
        }
        return new EligibilityResult(false, reasons);
    }

    public boolean isEligible() {
        return eligible;
    }

    public List<String> getReasons() {
        return reasons;
    }

    @Override
    public String toString() {
        return "EligibilityResult{eligible=" + eligible + ", reasons=" + reasons + '}';
    }
}
