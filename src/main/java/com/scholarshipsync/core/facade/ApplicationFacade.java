package com.scholarshipsync.core.facade;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import com.scholarshipsync.common.integration.notification.StatusObserver;
import com.scholarshipsync.core.model.domain.Advertisement;
import com.scholarshipsync.core.model.domain.Application;
import com.scholarshipsync.core.model.domain.EligibilityCriteria;
import com.scholarshipsync.core.model.domain.Scholarship;
import com.scholarshipsync.core.model.domain.User;
import com.scholarshipsync.core.model.dto.Result;
import com.scholarshipsync.core.model.enums.Role;
import com.scholarshipsync.core.service.ApplicationService;
import com.scholarshipsync.core.service.ScholarshipService;
import com.scholarshipsync.common.util.Format;

/** Coordinates student application submission, draft and status workflows. */
public final class ApplicationFacade {
    private final AuthFacade auth;
    private final ScholarshipService scholarships;
    private final ApplicationService applications;
    private final AdvertisementFacade advertisements;
    private final SessionContext session;

    public ApplicationFacade(AuthFacade auth, ScholarshipService scholarships,
                             ApplicationService applications, AdvertisementFacade advertisements,
                             SessionContext session) {
        this.auth = auth;
        this.scholarships = scholarships;
        this.applications = applications;
        this.advertisements = advertisements;
        this.session = session;
    }

    public User getCurrentUser() { return auth.getCurrentUser(); }
    public void addStatusObserver(StatusObserver observer) { applications.addObserver(observer); }
    public Scholarship getScholarship(String id) { return scholarships.find(id); }
    public List<Advertisement> getPublishedAdvertisements() { return advertisements.getPublishedAdvertisements(); }
    public Advertisement getAdvertisementFor(String id) { return advertisements.getAdvertisementFor(id); }

    public List<Scholarship> getApplicableScholarships() {
        List<Scholarship> result = new ArrayList<>();
        User user = auth.getCurrentUser();
        if (user == null) return result;

        for (Advertisement advertisement : advertisements.getPublishedAdvertisements()) {
            Scholarship scholarship = scholarships.find(advertisement.getScholarshipId());
            if (scholarship != null && scholarship.isOpen()
                    && scholarship.getProgram().equals(user.getProgram())) {
                result.add(scholarship);
            }
        }
        return result;
    }

    public boolean hasApprovedScholarship(String studentId) {
        return applications.hasApproved(studentId);
    }

    public void setPreselectedScholarship(String id) { session.setPreselectedScholarshipId(id); }
    public String takePreselectedScholarship() { return session.takePreselectedScholarshipId(); }
    public void saveDraft(String studentId, Map<String, String> values) { session.saveDraft(studentId, values); }
    public Map<String, String> getDraft(String studentId) { return session.getDraft(studentId); }

    public Result submitApplication(Application application) {
        if (!auth.hasRole(Role.STUDENT)) {
            return Result.failure("You are not authorized to perform this action.");
        }

        Scholarship scholarship = scholarships.find(application.getScholarshipId());
        if (scholarship == null || !advertisements.isPublished(scholarship.getId())) {
            return Result.failure("This scholarship is not open for applications.");
        }
        if (!scholarship.isOpen()) {
            return Result.failure("The deadline for this scholarship has passed.");
        }
        if (!scholarship.getProgram().equals(application.getProgram())) {
            return Result.failure("You are not eligible: this scholarship is only for "
                    + scholarship.getProgram() + " students.");
        }
        if (applications.hasApproved(application.getStudentId())) {
            return Result.failure("You already have an approved scholarship, so you cannot apply for another one.");
        }
        if (applications.hasApplied(application.getStudentId(), scholarship.getId())) {
            return Result.failure("You have already submitted an application for this scholarship.");
        }

        String eligibilityProblem = criteriaProblem(application, scholarship);
        if (eligibilityProblem != null) return Result.failure(eligibilityProblem);

        applications.add(application);
        session.clearDraft(application.getStudentId());
        return Result.success("Application submitted successfully.\nApplication ID: "
                + application.getId() + "\nStatus: Pending");
    }

    public List<Application> getMyApplications() {
        User user = auth.getCurrentUser();
        return user == null ? new ArrayList<>() : applications.getForStudent(user.getId());
    }

    private String criteriaProblem(Application application, Scholarship scholarship) {
        EligibilityCriteria criteria = scholarship.getCriteria();
        if (application.getCgpa() < criteria.getMinCgpa()) {
            return "Eligibility not met: the minimum CGPA is " + Format.cgpa(criteria.getMinCgpa()) + ".";
        }
        if (criteria.getMaxIncome() > 0 && application.getFamilyIncome() > criteria.getMaxIncome()) {
            return "Eligibility not met: family income must not exceed "
                    + Format.money(criteria.getMaxIncome()) + ".";
        }
        return null;
    }
}
