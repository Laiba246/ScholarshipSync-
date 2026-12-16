package com.scholarshipsync.core.model.domain;

import java.time.LocalDate;
import java.time.LocalTime;

/** Interview scheduled for a shortlisted scholarship application. */
public final class Interview {
    private final long id;
    private final String applicationId;
    private final LocalDate date;
    private final LocalTime time;
    private final String mode;
    private final String venue;

    public Interview(long id, String applicationId, LocalDate date, LocalTime time, String mode, String venue) {
        this.id=id; this.applicationId=applicationId; this.date=date; this.time=time; this.mode=mode; this.venue=venue;
    }
    public long getId(){return id;}
    public String getApplicationId(){return applicationId;}
    public LocalDate getDate(){return date;}
    public LocalTime getTime(){return time;}
    public String getMode(){return mode;}
    public String getVenue(){return venue;}
}
