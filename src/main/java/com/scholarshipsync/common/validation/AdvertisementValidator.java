package com.scholarshipsync.common.validation;

import com.scholarshipsync.common.exception.ValidationException;
import com.scholarshipsync.common.validation.common.ValidationSupport;
import java.time.LocalDate;

public final class AdvertisementValidator {
    public void validate(String scholarshipId, String text, LocalDate deadline) {
        if (ValidationSupport.isBlank(scholarshipId)) throw new ValidationException("Select a scholarship.");
        if (ValidationSupport.isBlank(text)) throw new ValidationException("Advertisement text is required.");
        if (deadline == null) throw new ValidationException("Application deadline is required.");
    }
}
