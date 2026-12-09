package com.hospital.backend.model.ipc;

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
@Document(collection = "ipc_hai_tracking")
public class IpcHaiTrackingRecord {
    @Id
    private String id;
    private String surveillanceCaseId;
    private String haiCategory;
    private String caseDefinitionVersion;
    private String facilityId;
}
