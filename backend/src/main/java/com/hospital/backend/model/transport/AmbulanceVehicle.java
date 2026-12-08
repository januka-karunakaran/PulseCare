package com.hospital.backend.model.transport;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "transport_vehicles")
public class AmbulanceVehicle {
    @Id
    private String id;

    @Indexed(unique = true)
    private String vehicleCode;

    @Indexed
    private String facilityId;

    private String stationCode;
    private String vehicleClass;
    private int capacity = 1;
    private String status = "OUT_OF_SERVICE";

    @Version
    private Long version;
}
