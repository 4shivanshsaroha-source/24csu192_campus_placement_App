package com.careerconnect.dto.response;

import java.util.List;

public class EligibilityResponse {
    private String studentId;
    private String driveId;
    private boolean eligible;
    private List<String> reasons;

    public static EligibilityResponse of(String studentId, String driveId,
                                         boolean eligible, List<String> reasons) {
        EligibilityResponse r = new EligibilityResponse();
        r.studentId = studentId;
        r.driveId = driveId;
        r.eligible = eligible;
        r.reasons = reasons;
        return r;
    }

    public String getStudentId() { return studentId; }
    public String getDriveId() { return driveId; }
    public boolean isEligible() { return eligible; }
    public List<String> getReasons() { return reasons; }
}
