package com.hospital.backend.model.transport;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Document(collection = "transport_vehicle_inspections")
public class VehicleInspectionRecord {
    @Id
    private String id;
    private String vehicleCode;
    private String inspectedBy;
    private boolean passed;
    private boolean criticalDefectFound;
    private Instant inspectedAtUtc = Instant.now();
    private boolean immutable = true;
}
