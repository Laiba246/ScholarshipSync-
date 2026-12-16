package com.scholarshipsync.common.validation;

import com.scholarshipsync.common.exception.ValidationException;
import com.scholarshipsync.core.model.domain.Scholarship;
import com.scholarshipsync.common.validation.common.ValidationSupport;
public final class ScholarshipValidator {
    public void validate(Scholarship scholarship) {
        if (scholarship == null) throw new ValidationException("Scholarship information is required.");
        if (ValidationSupport.isBlank(scholarship.getTitle())) throw new ValidationException("Scholarship title is required.");
        if (ValidationSupport.isBlank(scholarship.getDescription())) throw new ValidationException("Scholarship description is required.");
        if (ValidationSupport.isBlank(scholarship.getProgram())) throw new ValidationException("Academic program is required.");
        if (scholarship.getAmount() < 0 || scholarship.getSeats() < 1) throw new ValidationException("Amount and available seats must be valid.");
        if (!Scholarship.NEED_BASED.equals(scholarship.getCategory()) && !Scholarship.MERIT_BASED.equals(scholarship.getCategory())) throw new ValidationException("Select a valid scholarship category.");
    }
}
