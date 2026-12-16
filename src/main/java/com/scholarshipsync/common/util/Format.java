package com.scholarshipsync.common.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.Locale;

/**
 * Small helpers that turn values into text, so every screen shows
 * dates, CGPA and money in the same way.
 */
public final class Format {
    /** Strict, so that 31-02-2026 is rejected instead of being silently corrected. */
    public static final DateTimeFormatter DATE =
            DateTimeFormatter.ofPattern("dd-MM-uuuu").withResolverStyle(ResolverStyle.STRICT);

    private Format() {
    }

    public static String date(LocalDate date) {
        return date == null ? "Not set" : date.format(DATE);
    }

    public static String cgpa(double value) {
        return String.format(Locale.US, "%.2f", value);
    }

    public static String money(double value) {
        return "PKR " + String.format(Locale.US, "%,.0f", value);
    }
}
