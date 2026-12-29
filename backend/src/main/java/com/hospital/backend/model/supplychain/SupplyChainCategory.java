package com.hospital.backend.model.supplychain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "sc_categories")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "sc_cat_tenant_code_uidx", def = "{'facilityId': 1, 'code': 1}", unique = true),
        @CompoundIndex(name = "sc_cat_parent_idx", def = "{'facilityId': 1, 'parentCategoryId': 1}")
})
public class SupplyChainCategory {
    @Id
    private String id;
    @Builder.Default
    private String facilityId = "DEFAULT";
    private String code;
    private String name;
    private String parentCategoryId;
    private String description;
    @Builder.Default
    private boolean active = true;
    private Instant createdAt;
    private Instant updatedAt;
    @Version
    private Long version;
}
