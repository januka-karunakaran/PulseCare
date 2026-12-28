package com.hospital.backend.enums.interop;

public enum IntegrationTransactionStatus {
    RECEIVED,
    VALIDATED,
    PROCESSED,
    REJECTED,
    DUPLICATE_IGNORED,
    RETRY_SCHEDULED,
    DEAD_LETTERED,
    EXPORTED,
    CONSENT_DENIED
}
