package com.hospital.backend.dto.lis;

import com.hospital.backend.enums.OrderPriority;
import com.hospital.backend.enums.lis.LisDepartment;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateLisOrderRequest {

    @NotBlank(message = "Patient ID is required")
    private String patientId;

    private String encounterId;
    private String appointmentId;
    private String facilityId;

    @NotEmpty(message = "At least one test code is required")
    private List<String> testCodes;

    private OrderPriority priority;
    private LisDepartment primaryDepartment;
    private String clinicalNotes;
}
