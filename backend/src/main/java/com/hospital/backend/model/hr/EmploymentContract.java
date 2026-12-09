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
@Document(collection = "hr_employment_contracts")
public class EmploymentContract {
    @Id
    private String id;
    @Indexed
    private String employeeId;
    private String contractType;
    private LocalDate startDate;
    private LocalDate endDate;
    @Builder.Default
    private String status = "ACTIVE";
    private Integer version;
}
