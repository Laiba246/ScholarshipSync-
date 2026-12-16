package com.scholarshipsync.common.validation;

import com.scholarshipsync.common.exception.ValidationException;
import com.scholarshipsync.core.model.domain.Application;
import com.scholarshipsync.common.validation.common.ValidationSupport;
public final class ApplicationValidator {
    public void validate(Application application) {
        if (application == null) throw new ValidationException("Application information is required.");
        if (ValidationSupport.isBlank(application.getStudentId())) throw new ValidationException("Student registration number is required.");
        if (ValidationSupport.isBlank(application.getScholarshipId())) throw new ValidationException("Select a scholarship.");
        if (ValidationSupport.isBlank(application.getContact())) throw new ValidationException("Contact number is required.");
        if (ValidationSupport.isBlank(application.getStatement())) throw new ValidationException("Personal statement is required.");
        if (application.getCgpa() < 0 || application.getCgpa() > 4.0) throw new ValidationException("CGPA must be between 0 and 4.");
        if (application.getFamilyIncome() < 0) throw new ValidationException("Family income cannot be negative.");
        if (application.getDocuments().isEmpty()) throw new ValidationException("At least one supporting document is required.");
    }
}
