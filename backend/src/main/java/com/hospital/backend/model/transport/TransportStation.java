package com.hospital.backend.model.transport;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Data
@Document(collection = "transport_stations")
public class TransportStation {
    @Id
    private String id;

    @Indexed(unique = true)
    private String stationCode;

    @Indexed
    private String facilityId;

    private String name;
    private List<String> coverageLabels;
    private boolean active = true;
}
