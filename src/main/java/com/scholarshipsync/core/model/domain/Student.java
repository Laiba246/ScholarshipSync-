package com.scholarshipsync.core.model.domain;

import com.scholarshipsync.core.model.enums.Role;

/** Student profile: extends shared account details with academic and financial data. */
public final class Student extends User {
    private final double cgpa;
    private final double familyIncome;
    private final String scholarshipStatus;

    public Student(String registrationNumber, String name, String email, String program,
                   double cgpa, double familyIncome, String scholarshipStatus) {
        super(registrationNumber, name, email, Role.STUDENT, program);
        this.cgpa = cgpa;
        this.familyIncome = familyIncome;
        this.scholarshipStatus = scholarshipStatus;
    }
    public String getRegistrationNumber() { return getId(); }
    public double getCgpa() { return cgpa; }
    public double getFamilyIncome() { return familyIncome; }
    public String getScholarshipStatus() { return scholarshipStatus; }
}
