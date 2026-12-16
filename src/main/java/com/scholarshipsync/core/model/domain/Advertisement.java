package com.scholarshipsync.core.model.domain;

/**
 * A notice that tells students about a scholarship. It can be saved as a
 * draft or published so that students can see it.
 */
public class Advertisement {
    private final String id;
    private final String scholarshipId;
    private String text;
    private boolean published;

    public Advertisement(String id, String scholarshipId, String text, boolean published) {
        this.id = id;
        this.scholarshipId = scholarshipId;
        this.text = text;
        this.published = published;
    }

    public String getId() { return id; }
    public String getScholarshipId() { return scholarshipId; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public boolean isPublished() { return published; }
    public void setPublished(boolean published) { this.published = published; }

    public String getStatusLabel() {
        return published ? "Published" : "Draft";
    }
}
