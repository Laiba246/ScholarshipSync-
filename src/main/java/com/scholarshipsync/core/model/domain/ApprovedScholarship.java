package com.scholarshipsync.core.model.domain;

import java.time.LocalDate;

/** Approval record enforcing the one-approved-scholarship-per-student rule. */
public final class ApprovedScholarship {
    private final long approvalId;
    private final String applicationId;
    private final String studentId;
    private final String scholarshipId;
    private final LocalDate approvalDate;

    public ApprovedScholarship(long approvalId, String applicationId, String studentId,
                               String scholarshipId, LocalDate approvalDate) {
        this.approvalId=approvalId; this.applicationId=applicationId; this.studentId=studentId;
        this.scholarshipId=scholarshipId; this.approvalDate=approvalDate;
    }
    public long getApprovalId(){return approvalId;}
    public String getApplicationId(){return applicationId;}
    public String getStudentId(){return studentId;}
    public String getScholarshipId(){return scholarshipId;}
    public LocalDate getApprovalDate(){return approvalDate;}
}
