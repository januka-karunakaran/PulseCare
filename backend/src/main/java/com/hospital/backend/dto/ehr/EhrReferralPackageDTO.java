package com.hospital.backend.dto.ehr;

import java.time.Instant;

public record EhrReferralPackageDTO(
    String patientId,
    String recipientFacility,
    Instant asOfUtc,
    String approvedBy,
    String transmissionMode
) {}
