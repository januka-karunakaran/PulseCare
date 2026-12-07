package com.hospital.backend.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "ed_ambulance_handoffs")
public class EdAmbulanceHandoff {
    @Id
    private String id;
    @Indexed(unique = true)
    private String visitId;
    private String sbarSummary;
    private String dataSource; // MANUAL_EXTERNAL_DISPATCH_NOT_CONNECTED
    private String sendingCrew;
    private String receivingClinicianId;
    private boolean accepted;
    private Instant acceptedAt;
}
