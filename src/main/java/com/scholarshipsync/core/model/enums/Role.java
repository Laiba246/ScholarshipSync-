package com.scholarshipsync.core.model.enums;

/**
 * The user roles supported by ScholarshipSync.
 */
public enum Role {
    STUDENT("Student"),
    ADMIN("Admin"),
    COMMITTEE("Scholarship Committee"),
    MARKETING("Marketing Officer");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
