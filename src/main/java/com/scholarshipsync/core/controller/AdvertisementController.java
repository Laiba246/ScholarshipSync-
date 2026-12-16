package com.scholarshipsync.core.controller;
import java.time.LocalDate;
import java.util.List;
import com.scholarshipsync.core.facade.AdvertisementFacade;
import com.scholarshipsync.core.model.domain.Advertisement;
import com.scholarshipsync.core.model.domain.Scholarship;
import com.scholarshipsync.core.model.dto.Result;
/** Handles marketing-officer advertisement creation, editing and publishing. */
public final class AdvertisementController {
    private final AdvertisementFacade facade;
    public AdvertisementController(AdvertisementFacade facade){this.facade=facade;}
    public List<Scholarship> getAdvertisableScholarships(){return facade.getAdvertisableScholarships();}
    public List<Advertisement> getAdvertisements(){return facade.getAdvertisements();}
    public Scholarship getScholarship(String id){return facade.getScholarship(id);}
    public Advertisement getAdvertisementFor(String id){return facade.getAdvertisementFor(id);}
    public Result saveAdvertisement(String id,String text,LocalDate deadline,boolean publish){return facade.saveAdvertisement(id,text,deadline,publish);}
}
