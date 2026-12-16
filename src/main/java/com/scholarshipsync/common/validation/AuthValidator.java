package com.scholarshipsync.common.validation;

import com.scholarshipsync.common.exception.ValidationException;
import com.scholarshipsync.common.validation.common.ValidationSupport;
public final class AuthValidator {
    public void validateLogin(String userId, String password) {
        if (ValidationSupport.isBlank(userId)) throw new ValidationException("User ID is required.");
        if (ValidationSupport.isBlank(password)) throw new ValidationException("Password is required.");
    }
}
