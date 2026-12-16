package com.scholarshipsync.common.validation.common;

import com.scholarshipsync.common.util.Format;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Input checks used by the screens. Each method returns null (or false)
 * when the text is not valid, so the screen can show a friendly message.
 */
public final class Validator {

    private Validator() {
    }

    public static boolean isBlank(String text) {
        return text == null || text.trim().isEmpty();
    }

    /** Registration numbers have 11 digits, e.g. 04072413020. */
    public static boolean isValidStudentId(String text) {
        return text != null && text.matches("\\d{11}");
    }

    /** Pakistani mobile number such as 03001234567 or +923001234567. */
    public static boolean isValidPhone(String text) {
        return text != null && text.trim().matches("(\\+92|0)3\\d{9}");
    }

    /** Parses a non-negative number such as 3.5 or 45,000. */
    public static Double parseNumber(String text) {
        if (text == null) {
            return null;
        }
        String clean = text.trim().replace(",", "");
        if (!clean.matches("\\d+(\\.\\d+)?")) {
            return null;
        }
        return Double.valueOf(clean);
    }

    public static Integer parseWholeNumber(String text) {
        if (text == null || !text.trim().matches("\\d{1,6}")) {
            return null;
        }
        return Integer.valueOf(text.trim());
    }

    /** Parses a date written as dd-MM-yyyy. */
    public static LocalDate parseDate(String text) {
        if (text == null) {
            return null;
        }
        try {
            return LocalDate.parse(text.trim(), Format.DATE);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
