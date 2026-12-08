package com.hospital.backend.model.transport;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Document(collection = "transport_crew_members")
public class TransportCrewMember {
    @Id
    private String id;

    @Indexed(unique = true)
    private String staffId;

    private String role;
    private String licenseNumber;
    private String credentialStatus = "NOT_VERIFIED";
    private Instant licenseExpiryUtc;
    private String verifiedBy;
}
