package com.scholarshipsync.common.integration.portal;

import com.scholarshipsync.common.exception.PortalException;
import com.scholarshipsync.core.model.constants.Programs;
import com.scholarshipsync.core.model.domain.Scholarship;
import com.scholarshipsync.core.model.dto.ScholarshipInfo;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * ADAPTER PATTERN: the PEEF portal sends one semicolon-separated line per
 * scholarship, so this adapter splits each line and converts it into our
 * ScholarshipInfo objects.
 */
public class PeefPortalAdapter implements PortalAdapter {

    private final PeefApi api = new PeefApi();

    @Override
    public String getPortalName() {
        return "PEEF Portal";
    }

    @Override
    public List<ScholarshipInfo> fetchScholarships() throws PortalException {
        List<ScholarshipInfo> result = new ArrayList<ScholarshipInfo>();
        for (String line : api.getLines()) {
            // PEEF line format: title;program;NEED or MERIT;closing date (yyyy-MM-dd);details
            String[] parts = line.split(";");
            String category = "NEED".equals(parts[2]) ? Scholarship.NEED_BASED : Scholarship.MERIT_BASED;
            result.add(new ScholarshipInfo(parts[0], getPortalName(), parts[4], category, parts[1],
                    LocalDate.parse(parts[3])));
        }
        return result;
    }

    /** Stands in for the real PEEF web service (the "adaptee"). Demo data only. */
    private static class PeefApi {
        List<String> getLines() {
            return Arrays.asList(
                    "PEEF Need-Based Scholarship;" + Programs.MATH + ";NEED;"
                            + LocalDate.now().plusDays(25) + ";Support for Mathematics students from low-income families.",
                    "PEEF Scholarship for Economics;" + Programs.ECONOMICS + ";MERIT;"
                            + LocalDate.now().plusDays(35) + ";Merit award for Economics students.",
                    "PEEF Chemistry Support Scholarship;" + Programs.CHEMISTRY + ";NEED;"
                            + LocalDate.now().plusDays(40) + ";Helps Chemistry students with tuition costs."
            );
        }
    }
}
