package com.hospital.backend.model.support;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "support_housekeeping_tasks")
public class HousekeepingTask {
    @Id
    private String id;
    private String facilityId;
    private String locationRef;
    private String category;
    @Builder.Default
    private String status = "ASSIGNED";
    private String verifiedBySupervisorId;
}
