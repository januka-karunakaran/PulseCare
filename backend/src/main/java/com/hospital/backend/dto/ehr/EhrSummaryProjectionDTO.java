package com.hospital.backend.dto.ehr;

import java.time.Instant;

public record EhrSummaryProjectionDTO(
    String patientId,
    Instant asOfUtc,
    String provenanceStatus,
    long encounterCount
) {}
