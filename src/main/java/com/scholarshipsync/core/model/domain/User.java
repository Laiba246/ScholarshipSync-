package com.scholarshipsync.core.model.domain;

import com.scholarshipsync.core.model.enums.Role;
/**
 * A person who can log in. Students also carry their academic program,
 * which decides which scholarships they are allowed to see and apply for.
 */
public class User {
    private final String id;
    private final String name;
    private final String email;
    private final Role role;
    private final String program;

    public User(String id, String name, String email, Role role, String program) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
        this.program = program;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public Role getRole() { return role; }
    public String getProgram() { return program; }
}
