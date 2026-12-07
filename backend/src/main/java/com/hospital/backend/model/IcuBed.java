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
@Document(collection = "icu_beds")
@CompoundIndex(name = "idx_icu_site_unit_bed_unique", def = "{'siteId': 1, 'unitCode': 1, 'bedCode': 1}", unique = true)
public class IcuBed {
    @Id
    private String id;
    private String siteId;
    private String unitCode;
    private String bedCode;
    private boolean ventilatorReady;
    private boolean isolationBed;
    private String status; // AVAILABLE, OCCUPIED, MAINTENANCE, CLEANING
    @Version
    private Long version;
}
