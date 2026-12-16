package com.scholarshipsync.core.view.common;

/**
 * What a screen is allowed to ask the main window to do.
 * Screens depend on this small interface instead of the whole MainFrame.
 */
public interface Navigator {
    void show(String screenName);

    void showHome();

    void logout();
}
