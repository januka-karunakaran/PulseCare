package com.hospital.backend.dto.ehr;

import java.time.Instant;

public record EhrObservationTrendDTO(
    String code,
    String value,
    String unit,
    String provenance,
    Instant observedAtUtc
) {}
