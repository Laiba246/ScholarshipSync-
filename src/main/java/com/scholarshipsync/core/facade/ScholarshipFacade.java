
package com.scholarshipsync.core.facade;

import java.util.List;

import com.scholarshipsync.core.model.domain.Scholarship;
import com.scholarshipsync.core.model.dto.Result;
import com.scholarshipsync.core.model.enums.Role;
import com.scholarshipsync.core.service.ApplicationService;
import com.scholarshipsync.core.service.ScholarshipService;

/** Coordinates admin scholarship-management and eligibility workflows. */
public final class ScholarshipFacade {

    private final AuthFacade auth;
    private final ScholarshipService scholarships;
    private final ApplicationService applications;

    public ScholarshipFacade(
            AuthFacade auth,
            ScholarshipService scholarships,
            ApplicationService applications) {

        this.auth = auth;
        this.scholarships = scholarships;
        this.applications = applications;
    }

    public List<Scholarship> getScholarships() {
        return scholarships.getAll();
    }

    public Scholarship getScholarship(String id) {
        return scholarships.find(id);
    }

    public Result saveScholarship(Scholarship scholarship) {
        if (!auth.hasRole(Role.ADMIN)) {
            return Result.failure("You are not authorized to perform this action.");
        }

        String ownId = scholarship.getId() == null ? "" : scholarship.getId();

        if (scholarships.titleExists(scholarship.getTitle(), ownId)) {
            return Result.failure("A scholarship with this name already exists.");
        }

        scholarships.save(scholarship);

        return Result.success(
                "Scholarship Saved Successfully (" + scholarship.getId() + ")."
        );
    }

    public Result deleteScholarship(String id) {
        if (!auth.hasRole(Role.ADMIN)) {
            return Result.failure("You are not authorized to perform this action.");
        }

        if (applications.hasApplicationsFor(id)) {
            return Result.failure(
                    "This scholarship already has applications, so it cannot be deleted."
            );
        }

        scholarships.delete(id);

        return Result.success("Scholarship deleted.");
    }

    public Result saveCriteria(
            String scholarshipId,
            String program,
            double minCgpa,
            double maxIncome,
            List<String> documents) {

        if (!auth.hasRole(Role.ADMIN)) {
            return Result.failure("You are not authorized to perform this action.");
        }

        Scholarship scholarship = scholarships.find(scholarshipId);

        if (scholarship == null) {
            return Result.failure(
                    "The selected scholarship could not be found."
            );
        }

        scholarship.setProgram(program);

        scholarship.getCriteria().set(
                minCgpa,
                maxIncome,
                documents
        );

        // Save scholarship and eligibility criteria to MySQL.
        scholarships.save(scholarship);

        return Result.success(
                "Eligibility Criteria Saved Successfully."
        );
    }
}
