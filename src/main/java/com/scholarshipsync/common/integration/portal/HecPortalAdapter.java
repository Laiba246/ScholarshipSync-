package com.scholarshipsync.common.integration.portal;

import com.scholarshipsync.common.exception.PortalException;
import com.scholarshipsync.core.model.constants.Programs;
import com.scholarshipsync.core.model.dto.ScholarshipInfo;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * ADAPTER PATTERN: converts the HEC portal's data (arrays of text) into
 * our ScholarshipInfo objects.
 */
public class HecPortalAdapter implements PortalAdapter {

    private final HecApi api = new HecApi();

    @Override
    public String getPortalName() {
        return "HEC Portal";
    }

    @Override
    public List<ScholarshipInfo> fetchScholarships() throws PortalException {
        List<ScholarshipInfo> result = new ArrayList<>();
        for (String[] row : api.getRows()) {
            // HEC row format: {title, type, program, closing date (yyyy-MM-dd), details}
            result.add(new ScholarshipInfo(row[0], getPortalName(), row[4], row[1], row[2],
                    LocalDate.parse(row[3])));
        }
        return result;
    }

    /** Stands in for the real HEC web service (the "adaptee"). Demo data only. */
    private static class HecApi {
        String[][] getRows() {
            return new String[][]{
                    {"HEC Need-Based Scholarship", "Need-Based", Programs.CS,
                            LocalDate.now().plusDays(30).toString(),
                            "Financial support for students with limited family income."},
                    {"HEC Merit Scholarship for Mathematics", "Merit-Based", Programs.MATH,
                            LocalDate.now().plusDays(45).toString(),
                            "Awarded to top-performing Mathematics students."},
                    {"HEC Hardship Support Scholarship", "Need-Based", Programs.PHYSICS,
                            LocalDate.now().plusDays(50).toString(),
                            "Covers tuition for Physics students facing financial hardship."}
            };
        }
    }
}
