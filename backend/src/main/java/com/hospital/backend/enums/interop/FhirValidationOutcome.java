package com.hospital.backend.enums.interop;

public enum FhirValidationOutcome {
    STRUCTURALLY_VALID,
    PROFILE_VALIDATED,
    TERMINOLOGY_VALIDATED,
    PARTIALLY_VALIDATED,
    INVALID,
    UNSUPPORTED
}
