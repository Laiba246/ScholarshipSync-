package com.scholarshipsync.core.model.domain;

import com.scholarshipsync.core.model.constants.Programs;
import java.time.LocalDate;

/**
 * A scholarship offered by the university (Need-Based or Merit-Based)
 * for one academic program.
 */
public class Scholarship {
    public static final String NEED_BASED = "Need-Based";
    public static final String MERIT_BASED = "Merit-Based";
    public static final String[] CATEGORIES = {NEED_BASED, MERIT_BASED};

    private String id;
    private String title = "";
    private String description = "";
    private String category = NEED_BASED;
    private String program = Programs.ALL[0];
    private double amount;
    private int seats;
    private LocalDate deadline;
    private EligibilityCriteria criteria = new EligibilityCriteria();

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getProgram() { return program; }
    public void setProgram(String program) { this.program = program; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public int getSeats() { return seats; }
    public void setSeats(int seats) { this.seats = seats; }
    public LocalDate getDeadline() { return deadline; }
    public void setDeadline(LocalDate deadline) { this.deadline = deadline; }
    public EligibilityCriteria getCriteria() { return criteria; }

    /** True while students can still apply (deadline today or later). */
    public boolean isOpen() {
        return deadline != null && !LocalDate.now().isAfter(deadline);
    }

    /** Short text such as "SCH-001 - HEC Need-Based Scholarship" for drop-down lists. */
    public String getLabel() {
        return id + " - " + title;
    }
}
