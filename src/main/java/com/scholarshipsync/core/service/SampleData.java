
package com.scholarshipsync.core.service;

import com.scholarshipsync.core.model.constants.Programs;
import com.scholarshipsync.core.model.domain.Application;
import com.scholarshipsync.core.model.domain.EligibilityCriteria;
import com.scholarshipsync.core.model.domain.SubmittedDocument;
import com.scholarshipsync.core.model.domain.User;
import com.scholarshipsync.core.model.enums.ApplicationStatus;
import com.scholarshipsync.core.model.enums.Role;

import java.time.LocalDate;

public final class SampleData {

    private SampleData() {
    }

    public static void load(AuthService auth, ScholarshipService scholarships,
                        ApplicationService applications) {
    loadUsers(auth);
}

    private static void loadUsers(AuthService auth) {
        auth.addUser(new User("04072413020", "Laiba Iftikhar",
                "laiba.iftikhar@student.qau.edu.pk", Role.STUDENT, Programs.CS), "student123");

        auth.addUser(new User("04072413040", "Fajar Naeem Rana",
                "fajar.naeem@student.qau.edu.pk", Role.STUDENT, Programs.CS), "student123");

        auth.addUser(new User("04072413055", "Ayesha Khan",
                "ayesha.khan@student.qau.edu.pk", Role.STUDENT, Programs.MATH), "student123");

        auth.addUser(new User("04072413061", "Bilal Ahmed",
                "bilal.ahmed@student.qau.edu.pk", Role.STUDENT, Programs.CS), "student123");

        auth.addUser(new User("admin", "System Admin",
                "admin@qau.edu.pk", Role.ADMIN, "-"), "admin123");

        auth.addUser(new User("committee", "Committee Member",
                "committee@qau.edu.pk", Role.COMMITTEE, "-"), "committee123");

        auth.addUser(new User("marketing", "Marketing Officer",
                "marketing@qau.edu.pk", Role.MARKETING, "-"), "marketing123");
    }

    private static void loadApplications(ApplicationService service) {
        service.addDirect(application("APP-1001", "04072413040", "Fajar Naeem Rana",
                "fajar.naeem@student.qau.edu.pk", Programs.CS, "SCH-001",
                "HEC Need-Based Scholarship", 3.0, 30000,
                ApplicationStatus.PENDING, 6, SubmittedDocument.VERIFIED, true));

        service.addDirect(application("APP-1002", "04072413020", "Laiba Iftikhar",
                "laiba.iftikhar@student.qau.edu.pk", Programs.CS, "SCH-002",
                "Merit Excellence Award", 3.8, 40000,
                ApplicationStatus.PENDING, 4, SubmittedDocument.PENDING, false));

        service.addDirect(application("APP-1003", "04072413055", "Ayesha Khan",
                "ayesha.khan@student.qau.edu.pk", Programs.MATH, "SCH-003",
                "PEEF Need-Based Scholarship", 3.4, 25000,
                ApplicationStatus.APPROVED, 15, SubmittedDocument.VERIFIED, true));

        service.addDirect(application("APP-1004", "04072413055", "Ayesha Khan",
                "ayesha.khan@student.qau.edu.pk", Programs.MATH, "SCH-006",
                "Dean's Merit Scholarship", 3.4, 25000,
                ApplicationStatus.SHORTLISTED, 10, SubmittedDocument.VERIFIED, false));

        service.addDirect(application("APP-1005", "04072413061", "Bilal Ahmed",
                "bilal.ahmed@student.qau.edu.pk", Programs.CS, "SCH-002",
                "Merit Excellence Award", 3.7, 55000,
                ApplicationStatus.SHORTLISTED, 8, SubmittedDocument.VERIFIED, false));
    }

    private static Application application(
            String id, String studentId, String studentName, String email,
            String program, String scholarshipId, String scholarshipTitle,
            double cgpa, double income, ApplicationStatus status,
            int daysAgo, String docStatus, boolean withIncomeCertificate) {

        Application a = new Application();
        a.setId(id);
        a.setStudentId(studentId);
        a.setStudentName(studentName);
        a.setStudentEmail(email);
        a.setProgram(program);
        a.setScholarshipId(scholarshipId);
        a.setScholarshipTitle(scholarshipTitle);
        a.setCgpa(cgpa);
        a.setFamilyIncome(income);
        a.setContact("03001234567");
        a.setStatement("I would be grateful for the opportunity to continue my studies.");
        a.setStatus(status);
        a.setSubmittedDate(LocalDate.now().minusDays(daysAgo));

        String first = studentName.split(" ")[0].toLowerCase();

        a.getDocuments().add(new SubmittedDocument(
                EligibilityCriteria.TRANSCRIPT, first + "_transcript.pdf", docStatus));

        a.getDocuments().add(new SubmittedDocument(
                EligibilityCriteria.CNIC, first + "_cnic.jpg", docStatus));

        if (withIncomeCertificate) {
            a.getDocuments().add(new SubmittedDocument(
                    EligibilityCriteria.INCOME, first + "_income.pdf", docStatus));
        }

        return a;
    }
}
