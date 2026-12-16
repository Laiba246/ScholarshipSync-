
package com.scholarshipsync.core.facade;

import java.time.LocalDate;
import java.util.List;

import com.scholarshipsync.common.integration.notification.EmailNotifier;
import com.scholarshipsync.common.util.Format;
import com.scholarshipsync.core.model.domain.Application;
import com.scholarshipsync.core.model.domain.EligibilityCriteria;
import com.scholarshipsync.core.model.domain.Scholarship;
import com.scholarshipsync.core.model.domain.SubmittedDocument;
import com.scholarshipsync.core.model.dto.Result;
import com.scholarshipsync.core.model.enums.ApplicationStatus;
import com.scholarshipsync.core.model.enums.Role;
import com.scholarshipsync.core.repository.interfaces.InterviewRepository;
import com.scholarshipsync.core.service.ApplicationService;
import com.scholarshipsync.core.service.ScholarshipService;

public final class CommitteeFacade {

    private final AuthFacade auth;
    private final ScholarshipService scholarships;
    private final ApplicationService applications;
    private final InterviewRepository interviews;
    private final EmailNotifier emailNotifier;
    private final SessionContext session;

    public CommitteeFacade(AuthFacade auth,
                           ScholarshipService scholarships,
                           ApplicationService applications,
                           InterviewRepository interviews,
                           EmailNotifier emailNotifier,
                           SessionContext session) {

        this.auth = auth;
        this.scholarships = scholarships;
        this.applications = applications;
        this.interviews = interviews;
        this.emailNotifier = emailNotifier;
        this.session = session;
    }

    public List<Application> getApplications(ApplicationStatus... statuses) {
        return applications.getByStatus(statuses);
    }

    public Scholarship getScholarship(String id) {
        return scholarships.find(id);
    }

    public boolean hasApprovedScholarship(String id) {
        return applications.hasApproved(id);
    }

    public void setPreselectedApplication(String id) {
        session.setPreselectedApplicationId(id);
    }

    public String takePreselectedApplication() {
        return session.takePreselectedApplicationId();
    }

    public String getEligibilityProblem(Application application) {

        Scholarship scholarship =
                scholarships.find(application.getScholarshipId());

        return scholarship == null
                ? "The scholarship no longer exists."
                : criteriaProblem(application, scholarship);
    }

    public Result setDocumentStatus(String applicationId,
                                    int documentIndex,
                                    String status) {

        if (!auth.hasRole(Role.COMMITTEE)) {
            return denied();
        }

        if (!SubmittedDocument.VERIFIED.equals(status)
                && !SubmittedDocument.INVALID.equals(status)
                && !SubmittedDocument.PENDING.equals(status)) {
            return Result.failure("Invalid document status.");
        }

        Application application = applications.find(applicationId);

        if (application == null || documentIndex < 0
                || documentIndex >= application.getDocuments().size()) {
            return Result.failure("The document could not be found.");
        }

        SubmittedDocument document =
                application.getDocuments().get(documentIndex);

        applications.updateDocumentStatus(
                applicationId,
                document.getType(),
                document.getFileName(),
                status
        );

        document.setStatus(status);

        return Result.success("Document marked as " + status + ".");
    }

    public Result shortlist(String id) {

        if (!auth.hasRole(Role.COMMITTEE)) {
            return denied();
        }

        Application application = applications.find(id);

        if (application == null) {
            return Result.failure("The application could not be found.");
        }

        if (application.getStatus() != ApplicationStatus.PENDING) {
            return Result.failure(
                    "Only pending applications can be shortlisted.");
        }

        if (!SubmittedDocument.VERIFIED.equals(
                application.getVerificationStatus())) {
            return Result.failure(
                    "The documents are not fully verified yet.");
        }

        String problem = getEligibilityProblem(application);

        if (problem != null) {
            return Result.failure(problem);
        }

        applications.updateStatus(
                application,
                ApplicationStatus.SHORTLISTED,
                null
        );

        return Result.success("Shortlisted.");
    }

    public Result scheduleInterview(String id,
                                    LocalDate date,
                                    String time,
                                    String mode,
                                    String venue) {

        if (!auth.hasRole(Role.COMMITTEE)) {
            return denied();
        }

        Application application = applications.find(id);

        if (application == null) {
            return Result.failure("The application could not be found.");
        }

        if (application.getStatus() != ApplicationStatus.SHORTLISTED) {
            return Result.failure(
                    "Interviews can only be scheduled for shortlisted applications.");
        }

        try {
            interviews.saveForApplication(
                    id,
                    date.toString(),
                    time,
                    mode,
                    venue
            );
        } catch (RuntimeException e) {
            return Result.failure(
                    "Could not save interview details: " + e.getMessage());
        }

        application.setInterviewInfo(
                Format.date(date) + " at " + time
                + " (" + mode + ": " + venue + ")"
        );

        applications.updateStatus(
                application,
                ApplicationStatus.INTERVIEW,
                null
        );

        return Result.success(
                "Interview scheduled for " + application.getStudentName()
                + " on " + application.getInterviewInfo() + "."
        );
    }

    public Result approve(String id, String remarks) {

        if (!auth.hasRole(Role.COMMITTEE)) {
            return denied();
        }

        Application application = applications.find(id);

        if (application == null) {
            return Result.failure("The application could not be found.");
        }

        if (application.getStatus() != ApplicationStatus.SHORTLISTED
                && application.getStatus() != ApplicationStatus.INTERVIEW) {
            return Result.failure(
                    "Only shortlisted applications can be approved.");
        }

        if (applications.hasApproved(application.getStudentId())) {
            return Result.failure(
                    "This student already has an approved scholarship.\n"
                    + "The approval was refused and the status is unchanged.");
        }

        if (!SubmittedDocument.VERIFIED.equals(
                application.getVerificationStatus())) {
            return Result.failure(
                    "All documents must be verified before approval.");
        }

        applications.updateStatus(
                application,
                ApplicationStatus.APPROVED,
                remarks
        );

        return Result.success(
                "Application " + application.getId() + " approved.\n"
                + emailNotifier.getLastMessage()
        );
    }

    public Result reject(String id, String remarks) {

        if (!auth.hasRole(Role.COMMITTEE)) {
            return denied();
        }

        Application application = applications.find(id);

        if (application == null) {
            return Result.failure("The application could not be found.");
        }

        if (application.getStatus() != ApplicationStatus.SHORTLISTED
                && application.getStatus() != ApplicationStatus.INTERVIEW) {
            return Result.failure(
                    "Only shortlisted applications can be rejected.");
        }

        applications.updateStatus(
                application,
                ApplicationStatus.REJECTED,
                remarks
        );

        return Result.success(
                "Application " + application.getId() + " rejected.");
    }

    private String criteriaProblem(Application application,
                                   Scholarship scholarship) {

        EligibilityCriteria criteria = scholarship.getCriteria();

        if (application.getCgpa() < criteria.getMinCgpa()) {
            return "Eligibility not met: the minimum CGPA is "
                    + Format.cgpa(criteria.getMinCgpa()) + ".";
        }

        if (criteria.getMaxIncome() > 0
                && application.getFamilyIncome() > criteria.getMaxIncome()) {
            return "Eligibility not met: family income must not exceed "
                    + Format.money(criteria.getMaxIncome()) + ".";
        }

        return null;
    }

    private Result denied() {
        return Result.failure(
                "You are not authorized to perform this action.");
    }
}
