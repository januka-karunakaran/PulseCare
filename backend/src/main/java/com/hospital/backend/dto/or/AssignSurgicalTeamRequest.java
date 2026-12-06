package com.hospital.backend.dto.or;

import com.hospital.backend.enums.SurgicalTeamRole;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.Instant;

@Data
public class AssignSurgicalTeamRequest {
    @NotBlank
    private String caseId;
    @NotBlank
    private String staffId;
    @NotNull
    private SurgicalTeamRole role;
    @NotNull
    private Instant startAt;
    @NotNull
    private Instant endAt;
}
