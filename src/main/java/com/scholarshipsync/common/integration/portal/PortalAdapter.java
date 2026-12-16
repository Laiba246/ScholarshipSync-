package com.scholarshipsync.common.integration.portal;

import com.scholarshipsync.common.exception.PortalException;
import com.scholarshipsync.core.model.dto.ScholarshipInfo;
import java.util.List;

/**
 * ADAPTER PATTERN (target interface).
 * Every external portal speaks its own "language". The rest of our system
 * only knows this one interface, so a new portal can be added without
 * changing any screen (Open/Closed Principle).
 */
public interface PortalAdapter {
    String getPortalName();

    List<ScholarshipInfo> fetchScholarships() throws PortalException;
}
