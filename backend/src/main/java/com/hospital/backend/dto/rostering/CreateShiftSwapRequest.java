package com.hospital.backend.dto.rostering;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateShiftSwapRequest {

    @NotBlank(message = "My shift ID is required")
    private String requestorShiftId;

    @NotBlank(message = "Target shift ID is required")
    private String targetShiftId;

    @NotBlank(message = "Reason is required")
    private String reason;
}
