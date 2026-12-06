package com.hospital.backend.dto.or;

import com.hospital.backend.enums.SurgicalUrgency;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.Instant;

@Data
public class CreateSurgicalCaseRequest {
    @NotBlank
    private String patientId;
    @NotBlank
    private String encounterId;
    @NotBlank
    private String procedureCode;
    @NotBlank
    private String procedureName;
    @NotNull
    private SurgicalUrgency urgency;
    private String siteOrLaterality;
    @NotBlank
    private String primarySurgeonId;
    private Instant plannedStartAt;
    private Instant plannedEndAt;
    private String idempotencyKey;
}
