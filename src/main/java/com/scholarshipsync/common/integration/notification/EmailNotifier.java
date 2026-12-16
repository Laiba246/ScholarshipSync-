package com.scholarshipsync.common.integration.notification;

import com.scholarshipsync.core.model.domain.Application;
import com.scholarshipsync.core.model.enums.ApplicationStatus;
/**
 * OBSERVER PATTERN: sends (simulates) an approval email as soon as an
 * application becomes Approved. No real mail server is used yet.
 */
public class EmailNotifier implements StatusObserver {
    private String lastMessage = "";

    @Override
    public void onStatusChanged(Application application) {
        if (application.getStatus() == ApplicationStatus.APPROVED) {
            lastMessage = "Approval email sent to " + application.getStudentEmail() + ".";
        } else {
            lastMessage = "";
        }
    }

    public String getLastMessage() {
        return lastMessage;
    }
}
