
package com.scholarshipsync.app;
import com.scholarshipsync.core.repository.mysql.MySQLApplicationRepository;
import com.scholarshipsync.core.repository.mysql.MySQLScholarshipRepository;
import com.scholarshipsync.core.repository.mysql.MySQLEligibilityRepository;
import com.scholarshipsync.core.repository.mysql.MySQLAdvertisementRepository;
import com.scholarshipsync.core.repository.mysql.MySQLUserRepository;
import com.scholarshipsync.core.repository.mysql.MySQLInterviewRepository;
import com.scholarshipsync.core.controller.*;
import com.scholarshipsync.core.facade.*;
import com.scholarshipsync.common.integration.notification.EmailNotifier;
import com.scholarshipsync.core.service.*;

public final class ApplicationConfig {

    private final AuthController authController;
    private final ScholarshipController scholarshipController;
    private final ImportController importController;
    private final StudentController studentController;
    private final CommitteeController committeeController;
    private final AdvertisementController advertisementController;

    public ApplicationConfig() {

        AuthService authService =
                new AuthService(new MySQLUserRepository());

        ScholarshipService scholarshipService =
                new ScholarshipService(
                        new MySQLScholarshipRepository(),
                        new MySQLEligibilityRepository(),
                        new MySQLAdvertisementRepository()
                );

        ApplicationService applicationService =
        new ApplicationService(new MySQLApplicationRepository());

        ImportService importService = new ImportService();

        EmailNotifier emailNotifier = new EmailNotifier();

        SampleData.load(authService, scholarshipService, applicationService);

        applicationService.addObserver(emailNotifier);

        SessionContext session = new SessionContext();

        AuthFacade authFacade =
                new AuthFacade(authService, session);

        AdvertisementFacade advertisementFacade =
                new AdvertisementFacade(authFacade, scholarshipService);

        ScholarshipFacade scholarshipFacade =
                new ScholarshipFacade(
                        authFacade, scholarshipService, applicationService);

        ImportFacade importFacade =
                new ImportFacade(authFacade, scholarshipService, importService);

        ApplicationFacade applicationFacade =
                new ApplicationFacade(
                        authFacade,
                        scholarshipService,
                        applicationService,
                        advertisementFacade,
                        session
                );

        CommitteeFacade committeeFacade =
        new CommitteeFacade(
                authFacade,
                scholarshipService,
                applicationService,
                new MySQLInterviewRepository(),
                emailNotifier,
                session
        );

        authController = new AuthController(authFacade);
        scholarshipController = new ScholarshipController(scholarshipFacade);
        importController = new ImportController(importFacade);
        studentController = new StudentController(applicationFacade);
        committeeController = new CommitteeController(committeeFacade);
        advertisementController = new AdvertisementController(advertisementFacade);
    }

    public AuthController auth() {
        return authController;
    }

    public ScholarshipController scholarships() {
        return scholarshipController;
    }

    public ImportController imports() {
        return importController;
    }

    public StudentController student() {
        return studentController;
    }

    public CommitteeController committee() {
        return committeeController;
    }

    public AdvertisementController advertisements() {
        return advertisementController;
    }
}
