package com.hospital.backend.model.lis;

/**
 * Shared safety and governance constants for Feature 18 LIS.
 */
public final class LisDomainConstants {

    private LisDomainConstants() {
    }

    public static final String CLINICAL_DISCLAIMER =
            "Laboratory results and flags are decision-support data only and require qualified clinical correlation.";

    public static final String UNAVAILABLE_REFERENCE_RANGE = "UNAVAILABLE";

    public static final String UNAVAILABLE_CRITICAL_RULE = "NO_APPROVED_CRITICAL_RULE";
}
