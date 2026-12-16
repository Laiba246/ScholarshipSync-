package com.scholarshipsync.core.model.domain;

import com.scholarshipsync.common.util.Format;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * The rules a student must satisfy to qualify for a scholarship:
 * minimum CGPA, maximum family income and the documents to upload.
 * A value of 0 means "no limit".
 */
public class EligibilityCriteria {
    public static final String TRANSCRIPT = "Transcript";
    public static final String CNIC = "CNIC / B-Form";
    public static final String INCOME = "Income Certificate";
    public static final String[] ALL_DOCUMENTS = {TRANSCRIPT, CNIC, INCOME};

    private boolean defined;
    private double minCgpa;
    private double maxIncome;
    private final Set<String> documents = new LinkedHashSet<String>();

    /** Creates criteria that have not been defined yet. */
    public EligibilityCriteria() {
    }

    public EligibilityCriteria(double minCgpa, double maxIncome, String... requiredDocuments) {
        set(minCgpa, maxIncome, Arrays.asList(requiredDocuments));
    }

    public void set(double minCgpa, double maxIncome, Collection<String> requiredDocuments) {
        this.defined = true;
        this.minCgpa = minCgpa;
        this.maxIncome = maxIncome;
        this.documents.clear();
        this.documents.addAll(requiredDocuments);
    }

    public boolean isDefined() { return defined; }
    public double getMinCgpa() { return minCgpa; }
    public double getMaxIncome() { return maxIncome; }
    public Set<String> getDocuments() { return documents; }

    /** A readable, multi-line summary used on several screens. */
    public String describe() {
        if (!defined) {
            return "Not defined yet.";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Minimum CGPA: ").append(minCgpa > 0 ? Format.cgpa(minCgpa) : "None").append("\n");
        sb.append("Maximum family income: ").append(maxIncome > 0 ? Format.money(maxIncome) : "No limit").append("\n");
        sb.append("Required documents: ");
        boolean first = true;
        for (String doc : documents) {
            if (!first) {
                sb.append(", ");
            }
            sb.append(doc);
            first = false;
        }
        return sb.toString();
    }
}
