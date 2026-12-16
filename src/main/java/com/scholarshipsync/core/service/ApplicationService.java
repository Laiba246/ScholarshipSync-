
package com.scholarshipsync.core.service;

import com.scholarshipsync.common.integration.notification.StatusObserver;
import com.scholarshipsync.core.model.domain.Application;
import com.scholarshipsync.core.model.enums.ApplicationStatus;
import com.scholarshipsync.core.repository.interfaces.ApplicationRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ApplicationService {

    private final ApplicationRepository repository;
    private final List<StatusObserver> observers = new ArrayList<StatusObserver>();

    public ApplicationService(ApplicationRepository repository) {
        this.repository = repository;
    }

    // Observer support

    public void addObserver(StatusObserver observer) {
        observers.add(observer);
    }

    private void notifyObservers(Application application) {
        for (StatusObserver observer : observers) {
            observer.onStatusChanged(application);
        }
    }

    // Queries

    public List<Application> getAll() {
        return repository.findAll();
    }

    public Application find(String id) {
        return repository.findById(id);
    }

    public List<Application> getForStudent(String studentId) {
        return repository.findByStudentId(studentId);
    }

    public List<Application> getByStatus(ApplicationStatus... statuses) {
        return repository.findByStatuses(statuses);
    }

    public boolean hasApproved(String studentId) {
        return repository.hasApprovedScholarship(studentId);
    }

    public boolean hasApplied(String studentId, String scholarshipId) {
        return repository.existsForStudentAndScholarship(studentId, scholarshipId);
    }

    public boolean hasApplicationsFor(String scholarshipId) {
        return repository.hasApplicationsForScholarship(scholarshipId);
    }

    // Changes

    public void add(Application application) {
        application.setId(repository.generateNextId());
        application.setSubmittedDate(LocalDate.now());
        application.setStatus(ApplicationStatus.PENDING);

        repository.save(application);
    }

    public void addDirect(Application application) {
        repository.save(application);
    }
public void updateDocumentStatus(String applicationId,
                                 String documentType,
                                 String fileName,
                                 String status) {

    repository.updateDocumentStatus(
            applicationId, documentType, fileName, status);
}
    public void updateStatus(Application application,
                             ApplicationStatus status, String remarks) {

        repository.updateStatus(application.getId(), status, remarks);

        application.setStatus(status);

        if (remarks != null) {
            application.setRemarks(remarks);
        }

        notifyObservers(application);
    }
}
