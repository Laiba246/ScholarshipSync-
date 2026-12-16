package com.scholarshipsync.common.validation;

import com.scholarshipsync.common.exception.ValidationException;
import java.util.List;
public final class EligibilityValidator {
    public void validate(double minimumCgpa, double maximumIncome, List<String> requiredDocuments) {
        if (!Double.isFinite(minimumCgpa) || minimumCgpa < 0 || minimumCgpa > 4.0) throw new ValidationException("Minimum CGPA must be between 0 and 4.");
        if (!Double.isFinite(maximumIncome) || maximumIncome < 0) throw new ValidationException("Maximum family income cannot be negative.");
        if (requiredDocuments == null) throw new ValidationException("Required document selection is missing.");
    }
}
