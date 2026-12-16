package com.scholarshipsync.core.view.common;

import com.scholarshipsync.core.model.enums.Role;
/**
 * Names of all screens, so they are never typed as loose strings.
 */
public final class Screens {
    public static final String LOGIN = "login";

    public static final String DASH_STUDENT = "dashStudent";
    public static final String DASH_ADMIN = "dashAdmin";
    public static final String DASH_COMMITTEE = "dashCommittee";
    public static final String DASH_MARKETING = "dashMarketing";

    public static final String VIEW_ADS = "viewAds";
    public static final String SUBMIT_APPLICATION = "submitApplication";
    public static final String APPLICATION_STATUS = "applicationStatus";

    public static final String IMPORT = "importScholarships";
    public static final String MANAGE = "manageScholarships";
    public static final String ELIGIBILITY = "defineEligibility";
    public static final String MANAGE_ACCOUNTS = "manageAccounts";

    public static final String REVIEW_DOCUMENTS = "reviewDocuments";
    public static final String SHORTLIST = "shortlistApplications";
    public static final String INTERVIEW = "scheduleInterview";
    public static final String APPROVE = "approveReject";

    public static final String ADVERTISE = "advertiseScholarship";

    private Screens() {
    }

    /** The dashboard that belongs to a role. */
    public static String homeFor(Role role) {
        return switch (role) {
            case STUDENT -> DASH_STUDENT;
            case ADMIN -> DASH_ADMIN;
            case COMMITTEE -> DASH_COMMITTEE;
            default -> DASH_MARKETING;
        };
    }
}
