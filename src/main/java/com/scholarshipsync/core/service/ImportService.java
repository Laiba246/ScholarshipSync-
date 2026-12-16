package com.scholarshipsync.core.service;

import com.scholarshipsync.common.exception.PortalException;
import com.scholarshipsync.common.integration.portal.HecPortalAdapter;
import com.scholarshipsync.common.integration.portal.PeefPortalAdapter;
import com.scholarshipsync.common.integration.portal.PortalAdapter;
import com.scholarshipsync.core.model.dto.ScholarshipInfo;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Keeps the list of known portals. To support a new portal, write one more
 * PortalAdapter and register it here; nothing else changes.
 */
public class ImportService {
    private final Map<String, PortalAdapter> portals = new LinkedHashMap<String, PortalAdapter>();

    public ImportService() {
        register(new HecPortalAdapter());
        register(new PeefPortalAdapter());
    }

    private void register(PortalAdapter adapter) {
        portals.put(adapter.getPortalName(), adapter);
    }

    public String[] getPortalNames() {
        return portals.keySet().toArray(new String[0]);
    }

    public List<ScholarshipInfo> fetch(String portalName) throws PortalException {
        PortalAdapter adapter = portals.get(portalName);
        if (adapter == null) {
            throw new PortalException("Unknown portal: " + portalName);
        }
        return adapter.fetchScholarships();
    }
}
