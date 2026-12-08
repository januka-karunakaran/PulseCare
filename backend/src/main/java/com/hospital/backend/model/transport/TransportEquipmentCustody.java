package com.hospital.backend.model.transport;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "transport_equipment_custody")
public class TransportEquipmentCustody {
    @Id
    private String id;

    @Indexed(unique = true)
    private String equipmentBarcode;

    private String vehicleCode;
    private String status = "AVAILABLE";
}
