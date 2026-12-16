package com.scholarshipsync.core.controller;
import java.util.List;
import com.scholarshipsync.common.exception.PortalException;
import com.scholarshipsync.core.facade.ImportFacade;
import com.scholarshipsync.core.model.dto.Result;
import com.scholarshipsync.core.model.dto.ScholarshipInfo;
/** Handles the import-scholarship screen and portal selection actions. */
public final class ImportController {
    private final ImportFacade facade;
    public ImportController(ImportFacade facade){this.facade=facade;}
    public String[] getPortalNames(){return facade.getPortalNames();}
    public List<ScholarshipInfo> fetchFromPortal(String name)throws PortalException{return facade.fetchFromPortal(name);}
    public boolean isDuplicate(ScholarshipInfo info){return facade.isDuplicate(info);}
    public Result importScholarships(List<ScholarshipInfo> items){return facade.importScholarships(items);}
}
