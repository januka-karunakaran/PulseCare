package com.hospital.backend.model.ipc;

import java.time.Instant;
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
@Document(collection = "ipc_isolation_precautions")
public class IpcIsolationPrecaution {
    @Id
    private String id;
    @Indexed
    private String patientId;
    private String encounterId;
    private String facilityId;
    private String precautionType;
    private String orderingClinicianId;
    private String discontinuedByClinicianId;
    @Builder.Default
    private String status = "ACTIVE";
    private Instant startedAtUtc;
    private Instant discontinuedAtUtc;
}
