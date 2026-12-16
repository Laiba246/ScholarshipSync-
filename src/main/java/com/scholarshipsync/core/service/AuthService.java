
package com.scholarshipsync.core.service;

import com.scholarshipsync.common.util.PasswordUtils;
import com.scholarshipsync.core.model.domain.User;
import com.scholarshipsync.core.model.dto.Result;
import com.scholarshipsync.core.model.enums.Role;
import com.scholarshipsync.core.repository.interfaces.UserRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AuthService {

    private final List<User> users = new ArrayList<>();
    private final Map<String, String> passwords = new HashMap<>();
    private final UserRepository userRepository;

    public AuthService() {
        this(null);
    }

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void addUser(User user, String password) {
        users.add(user);
        passwords.put(user.getId(), password);
    }

    public synchronized Result createUser(User user, String password) {

        if (user == null || user.getId() == null || user.getId().trim().isEmpty()
                || !user.getId().equals(user.getId().trim())
                || user.getName() == null || user.getName().trim().isEmpty()
                || user.getEmail() == null || user.getEmail().trim().isEmpty()
                || user.getRole() == null || password == null || password.length() < 8) {
            return Result.failure("Please provide valid account details and a password of at least 8 characters.");
        }

        for (User existing : users) {
            if (existing.getId().equalsIgnoreCase(user.getId())) {
                return Result.failure("An account with this ID or username already exists.");
            }
            if (existing.getEmail().equalsIgnoreCase(user.getEmail())) {
                return Result.failure("An account with this email address already exists.");
            }
        }

        if (userRepository != null) {

            if (userRepository.findById(user.getId()) != null) {
                return Result.failure("An account with this ID or username already exists.");
            }

            if (userRepository.existsByEmail(user.getEmail())) {
                return Result.failure("An account with this email address already exists.");
            }

            String passwordHash = PasswordUtils.hash(password);

            userRepository.saveAccount(user, passwordHash);

            return Result.success("Account created for " + user.getName() + ".");
        }

        users.add(user);
        passwords.put(user.getId(), PasswordUtils.hash(password));

        return Result.success("Account created for " + user.getName() + ".");
    }

    public User login(Role role, String id, String password) {

        if (role == null || id == null || password == null) {
            return null;
        }

        if (userRepository != null) {
            User user = userRepository.findById(id);

            if (user == null || user.getRole() != role) {
                return null;
            }

            String storedPassword = userRepository.findPasswordHashById(user.getId());

            if (PasswordUtils.verify(password, storedPassword)) {
                return user;
            }

            return null;
        }

        for (User user : users) {
            String storedPassword = passwords.get(user.getId());

            boolean passwordMatches = PasswordUtils.verify(password, storedPassword)
                    || password.equals(storedPassword);

            if (user.getRole() == role
                    && user.getId().equalsIgnoreCase(id)
                    && passwordMatches) {
                return user;
            }
        }

        return null;
    }
}
