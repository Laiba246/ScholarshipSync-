
package com.scholarshipsync.core.facade;

import java.util.List;

import com.scholarshipsync.common.exception.PortalException;
import com.scholarshipsync.core.model.domain.Scholarship;
import com.scholarshipsync.core.model.dto.Result;
import com.scholarshipsync.core.model.dto.ScholarshipInfo;
import com.scholarshipsync.core.model.enums.Role;
import com.scholarshipsync.core.service.ImportService;
import com.scholarshipsync.core.service.ScholarshipService;

public final class ImportFacade {

    private final AuthFacade auth;
    private final ScholarshipService scholarships;
    private final ImportService imports;

    public ImportFacade(
            AuthFacade auth,
            ScholarshipService scholarships,
            ImportService imports) {

        this.auth = auth;
        this.scholarships = scholarships;
        this.imports = imports;
    }

    public String[] getPortalNames() {
        return imports.getPortalNames();
    }

    public List<ScholarshipInfo> fetchFromPortal(String name)
            throws PortalException {

        return imports.fetch(name);
    }

    public boolean isDuplicate(ScholarshipInfo info) {
        return scholarships.titleExists(info.getTitle(), null);
    }

    public Result importScholarships(List<ScholarshipInfo> fetched) {

        if (!auth.hasRole(Role.ADMIN)) {
            return Result.failure(
                    "You are not authorized to perform this action.");
        }

        int added = 0;
        int skipped = 0;

        for (ScholarshipInfo info : fetched) {

            if (isDuplicate(info)) {
                skipped++;
                continue;
            }

            Scholarship scholarship = new Scholarship();

            scholarship.setTitle(info.getTitle());
            scholarship.setDescription(info.getDetails());
            scholarship.setCategory(info.getCategory());
            scholarship.setProgram(info.getProgram());
            scholarship.setDeadline(info.getDeadline());

            // External portals do not provide these values.
            scholarship.setAmount(0.0);
            scholarship.setSeats(0);

            scholarships.save(scholarship);
            added++;
        }

        return Result.success(
                "Import Successful.\n"
                + added + " new scholarship(s) added, "
                + skipped + " duplicate(s) skipped."
        );
    }
}
