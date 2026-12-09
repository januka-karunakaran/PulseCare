package com.hospital.backend.model.ipc;

import java.time.Instant;
import java.util.List;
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
@Document(collection = "ipc_exposure_investigations")
public class IpcExposureInvestigation {
    @Id
    private String id;
    private String facilityId;
    private String locationRef;
    private Instant windowStartUtc;
    private Instant windowEndUtc;
    private List<String> contactIds;
    @Builder.Default
    private String status = "OPEN";
}
