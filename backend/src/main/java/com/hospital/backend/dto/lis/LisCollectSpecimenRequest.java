package com.hospital.backend.dto.lis;

import com.hospital.backend.enums.lis.LisDepartment;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LisCollectSpecimenRequest {

    private String expectedPatientId;

    @NotBlank(message = "Specimen type is required")
    private String specimenType;

    private String sourceSite;
    private String containerType;
    private LisDepartment department;
    private String notes;
}
