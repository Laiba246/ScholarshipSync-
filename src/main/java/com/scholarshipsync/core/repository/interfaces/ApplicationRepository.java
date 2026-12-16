package com.scholarshipsync.core.repository.interfaces;

import com.scholarshipsync.core.model.domain.Application;
import com.scholarshipsync.core.model.enums.ApplicationStatus;
import java.util.List;

public interface ApplicationRepository {

    String generateNextId();

    List<Application> findAll();

    Application findById(String id);

    List<Application> findByStudentId(String studentId);

    List<Application> findByStatuses(ApplicationStatus... statuses);

    void save(Application application);
    void updateDocumentStatus(String applicationId,
                          String documentType,
                          String fileName,
                          String status);

    void updateStatus(String applicationId, ApplicationStatus status, String remarks);

    boolean hasApprovedScholarship(String studentId);

    boolean existsForStudentAndScholarship(String studentId, String scholarshipId);

    boolean hasApplicationsForScholarship(String scholarshipId);
}