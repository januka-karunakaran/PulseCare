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
@Document(collection = "icu_units")
@CompoundIndex(name = "idx_icu_site_unit_unique", def = "{'siteId': 1, 'unitCode': 1}", unique = true)
public class IcuUnit {
    @Id
    private String id;
    private String siteId;
    private String unitCode;
    private String name;
    private int operationalCapacity;
    private boolean isolationCapable;
    private String status; // ACTIVE, INACTIVE
    @Version
    private Long version;
}
