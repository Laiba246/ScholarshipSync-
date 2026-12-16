
package com.scholarshipsync.core.facade;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.scholarshipsync.core.model.domain.Advertisement;
import com.scholarshipsync.core.model.domain.Scholarship;
import com.scholarshipsync.core.model.dto.Result;
import com.scholarshipsync.core.model.enums.Role;
import com.scholarshipsync.core.service.ScholarshipService;

/** Coordinates advertisement drafting, publishing and student visibility. */
public final class AdvertisementFacade {

    private final AuthFacade auth;
    private final ScholarshipService scholarships;

    public AdvertisementFacade(AuthFacade auth, ScholarshipService scholarships) {
        this.auth = auth;
        this.scholarships = scholarships;
    }

    public Scholarship getScholarship(String id) {
        return scholarships.find(id);
    }

    public List<Scholarship> getAdvertisableScholarships() {

        List<Scholarship> result = new ArrayList<>();

        System.out.println("\n========== ADVERTISABLE SCHOLARSHIP CHECK ==========");

        for (Scholarship scholarship : scholarships.getAll()) {

            System.out.println("-----------------------------------");
            System.out.println("ID: " + scholarship.getId());
            System.out.println("Title: " + scholarship.getTitle());
            System.out.println("Program: " + scholarship.getProgram());
            System.out.println("Criteria defined: "
                    + scholarship.getCriteria().isDefined());
            System.out.println("Deadline: " + scholarship.getDeadline());

            if (scholarship.getCriteria().isDefined()
                    && scholarship.getDeadline() != null) {

                result.add(scholarship);
                System.out.println("Result: INCLUDED");

            } else {

                System.out.println("Result: EXCLUDED");
            }
        }

        System.out.println("-----------------------------------");
        System.out.println("Total scholarships loaded: "
                + scholarships.getAll().size());
        System.out.println("Total advertisable scholarships: "
                + result.size());
        System.out.println("====================================================\n");

        return result;
    }

    public List<Advertisement> getAdvertisements() {
        return scholarships.getAdvertisements();
    }

    public Advertisement getAdvertisementFor(String scholarshipId) {
        return scholarships.findAdvertisementFor(scholarshipId);
    }

    public List<Advertisement> getPublishedAdvertisements() {

        List<Advertisement> result = new ArrayList<>();

        for (Advertisement advertisement : getAdvertisements()) {
            if (advertisement.isPublished()) {
                result.add(advertisement);
            }
        }

        return result;
    }

    public boolean isPublished(String scholarshipId) {
        return scholarships.isPublished(scholarshipId);
    }

    public Result saveAdvertisement(
            String scholarshipId,
            String text,
            LocalDate deadline,
            boolean publish) {

        if (!auth.hasRole(Role.MARKETING)) {
            return Result.failure(
                    "You are not authorized to advertise scholarships.");
        }

        Scholarship scholarship = scholarships.find(scholarshipId);

        if (scholarship == null) {
            return Result.failure(
                    "The selected scholarship could not be found.");
        }

        scholarship.setDeadline(deadline);

        scholarships.save(scholarship);

        Advertisement advertisement =
                scholarships.saveAdvertisement(
                        scholarshipId, text, publish);

        if (publish) {
            return Result.success(
                    "Advertisement " + advertisement.getId()
                    + " published successfully.\nStudents can now see it.");
        }

        return Result.success(
                "Advertisement " + advertisement.getId()
                + " saved as a draft.");
    }
}
