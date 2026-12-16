package com.scholarshipsync.core.controller;
import java.util.List;
import java.util.Map;
import com.scholarshipsync.core.facade.ApplicationFacade;
import com.scholarshipsync.core.model.domain.*;
import com.scholarshipsync.core.model.dto.Result;
import com.scholarshipsync.common.integration.notification.StatusObserver;
/** Handles student advertisement, application submission and status screens. */
public final class StudentController {
    private final ApplicationFacade facade;
    public StudentController(ApplicationFacade facade){this.facade=facade;}
    public User getCurrentUser(){return facade.getCurrentUser();}
    public void addStatusObserver(StatusObserver observer){facade.addStatusObserver(observer);}
    public List<Scholarship> getApplicableScholarships(){return facade.getApplicableScholarships();}
    public List<Advertisement> getPublishedAdvertisements(){return facade.getPublishedAdvertisements();}
    public Advertisement getAdvertisementFor(String id){return facade.getAdvertisementFor(id);}
    public Scholarship getScholarship(String id){return facade.getScholarship(id);}
    public boolean hasApprovedScholarship(String id){return facade.hasApprovedScholarship(id);}
    public void setPreselectedScholarship(String id){facade.setPreselectedScholarship(id);}
    public String takePreselectedScholarship(){return facade.takePreselectedScholarship();}
    public void saveDraft(String id,Map<String,String> values){facade.saveDraft(id,values);}
    public Map<String,String> getDraft(String id){return facade.getDraft(id);}
    public Result submitApplication(Application application){return facade.submitApplication(application);}
    public List<Application> getMyApplications(){return facade.getMyApplications();}
}
