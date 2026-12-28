package com.hospital.backend.dto.lis;

import com.hospital.backend.enums.lis.LisSpecimenRejectionCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LisRejectSpecimenRequest {

    @NotNull(message = "Rejection category is required")
    private LisSpecimenRejectionCategory rejectionCategory;

    @NotBlank(message = "Rejection reason details are required")
    private String rejectionReason;
}
