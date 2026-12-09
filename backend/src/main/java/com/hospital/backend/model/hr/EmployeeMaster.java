package com.hospital.backend.model.hr;

import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "hr_employee_masters")
@CompoundIndex(name = "uniq_user_facility", def = "{'userId': 1, 'facilityId': 1}", unique = true)
public class EmployeeMaster {
    @Id
    private String id;
    @Indexed(unique = true)
    private String employeeNumber;
    private String userId;
    private String facilityId;
    private String department;
    private String designation;
    private String category;
    private String employmentType;
    private LocalDate startDate;
    @Builder.Default
    private String status = "ONBOARDING";
}
