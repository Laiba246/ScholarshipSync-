package com.scholarshipsync.core.controller;
import java.util.List;
import com.scholarshipsync.core.facade.ScholarshipFacade;
import com.scholarshipsync.core.model.domain.Scholarship;
import com.scholarshipsync.core.model.dto.Result;
/** Handles admin scholarship and eligibility screen actions. */
public final class ScholarshipController {
    private final ScholarshipFacade facade;
    public ScholarshipController(ScholarshipFacade facade){this.facade=facade;}
    public List<Scholarship> getScholarships(){return facade.getScholarships();}
    public Scholarship getScholarship(String id){return facade.getScholarship(id);}
    public Result saveScholarship(Scholarship s){return facade.saveScholarship(s);}
    public Result deleteScholarship(String id){return facade.deleteScholarship(id);}
    public Result saveCriteria(String id,String program,double cgpa,double income,List<String> docs){return facade.saveCriteria(id,program,cgpa,income,docs);}
}
