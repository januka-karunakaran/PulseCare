package com.hospital.backend.dto.rostering;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssignShiftRequest {

    @NotBlank(message = "Roster period ID is required")
    private String rosterPeriodId;

    @NotBlank(message = "Shift template ID is required")
    private String shiftTemplateId;

    @NotBlank(message = "User ID is required")
    private String userId;

    @NotNull(message = "Shift date is required")
    private LocalDate date;

    private String notes;
}
