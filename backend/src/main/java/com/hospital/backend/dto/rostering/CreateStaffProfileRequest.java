package com.hospital.backend.dto.rostering;

import com.hospital.backend.enums.StaffRole;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateStaffProfileRequest {

    @NotBlank(message = "User ID is required")
    private String userId;

    @NotBlank(message = "Employee code is required")
    private String employeeCode;

    @NotNull(message = "Staff role is required")
    private StaffRole role;

    @NotBlank(message = "Department is required")
    private String department;

    private Double contractualHoursPerWeek;

    private List<String> primarySkills;

    private List<String> certifications;
}
