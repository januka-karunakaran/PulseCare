package com.hospital.backend.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "icu_bed_allocations")
public class IcuBedAllocation {
    @Id
    private String id;
    @Indexed
    private String bedId;
    @Indexed
    private String patientId;
    private String encounterId;
    private boolean active;
    @Indexed(unique = true, sparse = true)
    private String idempotencyKey;
    private String allocatedBy;
    private Instant allocatedAt;
    private Instant releasedAt;
    @Version
    private Long version;
}
