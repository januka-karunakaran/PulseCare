package com.hospital.backend.model.transport;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "transport_interfacility_transfers")
public class InterfacilityTransfer {
    @Id
    private String id;

    @Indexed(unique = true)
    private String transferId;

    private String sendingFacility;
    private String receivingFacility;
    private String receivingAcceptedBy;
    private String externalApiMode = "MANUAL_EXTERNAL_ACK";
    private String status = "PENDING_ACCEPTANCE";
}
