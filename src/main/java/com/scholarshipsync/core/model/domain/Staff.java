package com.scholarshipsync.core.model.domain;

import com.scholarshipsync.core.model.enums.Role;

/** Staff profile for an authorized scholarship-system employee. */
public final class Staff extends User {
    private final String designation;

    public Staff(String staffId, String name, String email, Role role, String designation) {
        super(staffId, name, email, role, "-");
        this.designation = designation;
    }
    public String getStaffId() { return getId(); }
    public String getDesignation() { return designation; }
}
