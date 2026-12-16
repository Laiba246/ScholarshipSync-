package com.scholarshipsync.core.model.domain;

import com.scholarshipsync.core.model.enums.ApplicationStatus;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * A student's request for one scholarship.
 */
public class Application {
    private String id;
    private String studentId;
    private String studentName;
    private String studentEmail;
    private String program;
    private String scholarshipId;
    private String scholarshipTitle;
    private String contact = "";
    private String statement = "";
    private String remarks = "";
    private String interviewInfo = "";
    private double cgpa;
    private double familyIncome;
    private LocalDate submittedDate = LocalDate.now();
    private ApplicationStatus status = ApplicationStatus.PENDING;
    private final List<SubmittedDocument> documents = new ArrayList<SubmittedDocument>();

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getStudentEmail() { return studentEmail; }
    public void setStudentEmail(String studentEmail) { this.studentEmail = studentEmail; }
    public String getProgram() { return program; }
    public void setProgram(String program) { this.program = program; }
    public String getScholarshipId() { return scholarshipId; }
    public void setScholarshipId(String scholarshipId) { this.scholarshipId = scholarshipId; }
    public String getScholarshipTitle() { return scholarshipTitle; }
    public void setScholarshipTitle(String scholarshipTitle) { this.scholarshipTitle = scholarshipTitle; }
    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }
    public String getStatement() { return statement; }
    public void setStatement(String statement) { this.statement = statement; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public String getInterviewInfo() { return interviewInfo; }
    public void setInterviewInfo(String interviewInfo) { this.interviewInfo = interviewInfo; }
    public double getCgpa() { return cgpa; }
    public void setCgpa(double cgpa) { this.cgpa = cgpa; }
    public double getFamilyIncome() { return familyIncome; }
    public void setFamilyIncome(double familyIncome) { this.familyIncome = familyIncome; }
    public LocalDate getSubmittedDate() { return submittedDate; }
    public void setSubmittedDate(LocalDate submittedDate) { this.submittedDate = submittedDate; }
    public ApplicationStatus getStatus() { return status; }
    public void setStatus(ApplicationStatus status) { this.status = status; }
    public List<SubmittedDocument> getDocuments() { return documents; }

    /** Overall document check: Invalid if any file is invalid, Verified if all are verified. */
    public String getVerificationStatus() {
        if (documents.isEmpty()) {
            return SubmittedDocument.PENDING;
        }
        boolean allVerified = true;
        for (SubmittedDocument doc : documents) {
            if (SubmittedDocument.INVALID.equals(doc.getStatus())) {
                return SubmittedDocument.INVALID;
            }
            if (!SubmittedDocument.VERIFIED.equals(doc.getStatus())) {
                allVerified = false;
            }
        }
        return allVerified ? SubmittedDocument.VERIFIED : SubmittedDocument.PENDING;
    }

    public String getLabel() {
        return id + " - " + studentName;
    }
}
