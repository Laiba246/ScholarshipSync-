package com.scholarshipsync.core.model.dto;

import java.time.LocalDate;

/**
 * Scholarship data received from an external portal (HEC, PEEF...)
 * after it has been converted into our own format by an adapter.
 */
public class ScholarshipInfo {
    private final String title;
    private final String source;
    private final String details;
    private final String category;
    private final String program;
    private final LocalDate deadline;

    public ScholarshipInfo(String title, String source, String details,
                           String category, String program, LocalDate deadline) {
        this.title = title;
        this.source = source;
        this.details = details;
        this.category = category;
        this.program = program;
        this.deadline = deadline;
    }

    public String getTitle() { return title; }
    public String getSource() { return source; }
    public String getDetails() { return details; }
    public String getCategory() { return category; }
    public String getProgram() { return program; }
    public LocalDate getDeadline() { return deadline; }
}
