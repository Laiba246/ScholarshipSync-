package com.scholarshipsync.common.validation.common;

/** Small reusable validation helpers shared by feature validators. */
public final class ValidationSupport {
    private ValidationSupport() { }
    public static boolean isBlank(String value) { return value == null || value.trim().isEmpty(); }
    public static boolean isPositive(double value) { return Double.isFinite(value) && value > 0; }
}
