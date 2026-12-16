package com.scholarshipsync.core.model.enums;

/**
 * The stages a scholarship application goes through.
 */
public enum ApplicationStatus {
    PENDING("Pending"),
    SHORTLISTED("Shortlisted"),
    INTERVIEW("Interview Scheduled"),
    APPROVED("Approved"),
    REJECTED("Rejected");

    private final String label;

    ApplicationStatus(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
