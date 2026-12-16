package com.scholarshipsync.core.view.common;

/**
 * Implemented by every screen. onShow() is called each time the screen
 * becomes visible, so it can reload fresh information.
 */
public interface Screen {
    void onShow();
}
