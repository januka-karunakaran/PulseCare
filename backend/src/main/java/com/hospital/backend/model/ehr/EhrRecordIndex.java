package com.hospital.backend.model.ehr;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Document(collection = "ehr_record_index")
public class EhrRecordIndex {
    @Id
    private String id;

    @Indexed(unique = true)
    private String ehrId;

    @Indexed(unique = true)
    private String patientId;

    private String facilityId;
    private Instant createdAtUtc = Instant.now();
}
