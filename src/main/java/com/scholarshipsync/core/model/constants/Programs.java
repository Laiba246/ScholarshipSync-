package com.scholarshipsync.core.model.constants;

/**
 * Academic programs offered by the university. In the real system the
 * university provides this list (SRS 2.1.8 Site Adaptation Requirements).
 */
public final class Programs {
    public static final String CS = "BS Computer Science";
    public static final String MATH = "BS Mathematics";
    public static final String PHYSICS = "BS Physics";
    public static final String ECONOMICS = "BS Economics";
    public static final String CHEMISTRY = "BS Chemistry";

    public static final String[] ALL = {CS, MATH, PHYSICS, ECONOMICS, CHEMISTRY};

    private Programs() {
    }
}
