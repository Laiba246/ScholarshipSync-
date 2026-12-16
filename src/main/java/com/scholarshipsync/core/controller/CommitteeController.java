package com.scholarshipsync.core.controller;
import java.time.LocalDate;
import java.util.List;
import com.scholarshipsync.core.facade.CommitteeFacade;
import com.scholarshipsync.core.model.domain.Application;
import com.scholarshipsync.core.model.domain.Scholarship;
import com.scholarshipsync.core.model.enums.ApplicationStatus;
import com.scholarshipsync.core.model.dto.Result;
/** Handles document review, shortlisting, interview and final-decision actions. */
public final class CommitteeController {
    private final CommitteeFacade facade;
    public CommitteeController(CommitteeFacade facade){this.facade=facade;}
    public List<Application> getApplications(ApplicationStatus... statuses){return facade.getApplications(statuses);}
    public Scholarship getScholarship(String id){return facade.getScholarship(id);}
    public boolean hasApprovedScholarship(String id){return facade.hasApprovedScholarship(id);}
    public String getEligibilityProblem(Application a){return facade.getEligibilityProblem(a);}
    public Result setDocumentStatus(String id,int index,String status){return facade.setDocumentStatus(id,index,status);}
    public Result shortlist(String id){return facade.shortlist(id);}
    public Result scheduleInterview(String id,LocalDate date,String time,String mode,String venue){return facade.scheduleInterview(id,date,time,mode,venue);}
    public Result approve(String id,String remarks){return facade.approve(id,remarks);}
    public Result reject(String id,String remarks){return facade.reject(id,remarks);}
    public void setPreselectedApplication(String id){facade.setPreselectedApplication(id);}
    public String takePreselectedApplication(){return facade.takePreselectedApplication();}
}
