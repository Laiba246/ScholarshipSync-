package com.scholarshipsync.core.facade;

import com.scholarshipsync.core.model.domain.User;
import com.scholarshipsync.core.model.dto.Result;
import com.scholarshipsync.core.model.enums.Role;
import com.scholarshipsync.core.service.AuthService;

/** Authentication and current-session facade. */
public final class AuthFacade {
    private final AuthService authService;
    private final SessionContext session;
    private User currentUser;

    public AuthFacade(AuthService authService, SessionContext session) {
        this.authService = authService;
        this.session = session;
    }

    public User login(Role role, String id, String password) {
        currentUser = authService.login(role, id, password);
        return currentUser;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void logout() {
        currentUser = null;
        session.clearNavigationState();
    }

    public boolean hasRole(Role role) {
        return currentUser != null && currentUser.getRole() == role;
    }

    public Result createAccount(User user, String password) {
        if (!hasRole(Role.ADMIN)) {
            return Result.failure("You are not authorized to create accounts.");
        }
        if (user == null || user.getRole() == null) {
            return Result.failure("A valid account type is required.");
        }
        if (user.getRole() == Role.ADMIN) {
            return Result.failure("Administrator accounts cannot be created from this screen.");
        }
        return authService.createUser(user, password);
    }
}
