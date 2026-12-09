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
@Document(collection = "ipc_outbreak_investigations")
public class IpcOutbreakInvestigation {
    @Id
    private String id;
    private String facilityId;
    private String title;
    @Builder.Default
    private String status = "SUSPECTED";
    private String confirmedByIpcLeadId;
    @Builder.Default
    private String publicHealthReportingStatus = "NOT_CONFIGURED";
}
