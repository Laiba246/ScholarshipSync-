package com.scholarshipsync.core.facade;

import java.util.HashMap;
import java.util.Map;

/** Holds temporary navigation selections and unsent form drafts for the current session. */
public final class SessionContext {
    private final Map<String, Map<String, String>> applicationDrafts = new HashMap<>();
    private String preselectedScholarshipId;
    private String preselectedApplicationId;

    public void saveDraft(String studentId, Map<String, String> values) {
        applicationDrafts.put(studentId, new HashMap<>(values));
    }

    public Map<String, String> getDraft(String studentId) {
        return applicationDrafts.get(studentId);
    }

    public void clearDraft(String studentId) {
        applicationDrafts.remove(studentId);
    }

    public void clearNavigationState() {
        preselectedScholarshipId = null;
        preselectedApplicationId = null;
    }

    public void setPreselectedScholarshipId(String id) {
        preselectedScholarshipId = id;
    }

    public String takePreselectedScholarshipId() {
        String id = preselectedScholarshipId;
        preselectedScholarshipId = null;
        return id;
    }

    public void setPreselectedApplicationId(String id) {
        preselectedApplicationId = id;
    }

    public String takePreselectedApplicationId() {
        String id = preselectedApplicationId;
        preselectedApplicationId = null;
        return id;
    }
}
