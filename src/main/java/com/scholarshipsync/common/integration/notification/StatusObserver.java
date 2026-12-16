package com.scholarshipsync.common.integration.notification;

import com.scholarshipsync.core.model.domain.Application;
/**
 * OBSERVER PATTERN (observer interface).
 * Anything that wants to know when an application's status changes
 * implements this one small method.
 */
public interface StatusObserver {
    void onStatusChanged(Application application);
}
