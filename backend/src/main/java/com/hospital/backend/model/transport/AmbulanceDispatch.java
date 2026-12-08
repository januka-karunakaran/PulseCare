package com.hospital.backend.model.transport;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "transport_dispatches")
public class AmbulanceDispatch {
    @Id
    private String id;

    @Indexed(unique = true)
    private String dispatchNumber;

    private String requestNumber;
    private String vehicleCode;
    private String status = "APPROVED";
}
