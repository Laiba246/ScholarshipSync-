package com.scholarshipsync.core.repository.interfaces;

import com.scholarshipsync.core.model.domain.User;

public interface UserRepository {

    User findById(String userId);

    String findPasswordHashById(String userId);

    boolean existsByEmail(String email);

    void saveAccount(User user, String passwordHash);
}