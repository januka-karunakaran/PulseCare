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
@Document(collection = "ed_bays")
@CompoundIndex(name = "idx_ed_site_zone_bay_unique", def = "{'siteId': 1, 'zoneCode': 1, 'bayCode': 1}", unique = true)
public class EdBay {
    @Id
    private String id;
    private String siteId;
    private String zoneCode;
    private String bayCode;
    private String status; // AVAILABLE, OCCUPIED, CLEANING, MAINTENANCE
    @Version
    private Long version;
}
