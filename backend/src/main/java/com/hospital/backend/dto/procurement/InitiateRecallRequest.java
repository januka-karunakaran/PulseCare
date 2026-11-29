package com.hospital.backend.dto.procurement;

import com.hospital.backend.enums.RecallLevel;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InitiateRecallRequest {

    @NotBlank(message = "Medicine ID is required")
    private String medicineId;

    @NotBlank(message = "Batch number is required")
    private String batchNumber;

    @NotBlank(message = "Recall reason is required")
    private String reason;

    private RecallLevel recallLevel;

    private String authorityReference;
}
