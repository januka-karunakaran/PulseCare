package com.hospital.backend.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "radiology_modalities")
@CompoundIndex(name = "idx_rad_site_room_unique", def = "{'siteId': 1, 'roomCode': 1}", unique = true)
public class RadiologyModality {
    @Id
    private String id;
    private String siteId;
    private String roomCode;
    private String modalityType; // XRAY, CT, MRI, ULTRASOUND
    private String status; // AVAILABLE, MAINTENANCE, ARCHIVED
    @Version
    private Long version;
}
