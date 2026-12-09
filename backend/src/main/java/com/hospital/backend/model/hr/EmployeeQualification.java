package com.hospital.backend.model.hr;

import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "hr_employee_qualifications")
public class EmployeeQualification {
    @Id
    private String id;
    @Indexed
    private String employeeId;
    private String title;
    private String registrationRef;
    private LocalDate expiryDate;
    @Builder.Default
    private String verificationStatus = "NOT_VERIFIED";
    private String reviewerStaffId;
}
