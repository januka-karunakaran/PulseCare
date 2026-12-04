package com.hospital.backend.dto.coordination;

import com.hospital.backend.enums.ClinicalTaskPriority;
import com.hospital.backend.enums.StaffRole;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateClinicalTaskRequest {

    @NotBlank(message = "Patient ID is required")
    private String patientId;

    private String admissionId;

    private String encounterId;

    @NotBlank(message = "Task title is required")
    private String title;

    private String description;

    @NotBlank(message = "Department is required")
    private String department;

    @NotNull(message = "Assigned role is required")
    private StaffRole assignedRole;

    private String assignedToUserId;

    private ClinicalTaskPriority priority;

    private Instant dueAt;
}
