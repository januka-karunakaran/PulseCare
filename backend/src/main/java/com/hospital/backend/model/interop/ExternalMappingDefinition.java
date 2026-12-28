package com.hospital.backend.model.interop;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@Document(collection = "interop_mapping_definitions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "interop_map_sys_res_idx", def = "{'systemId': 1, 'resourceType': 1, 'mappingVersion': -1}")
})
public class ExternalMappingDefinition {

    @Id
    private String id;

    private String systemId;

    private String resourceType;

    private Integer mappingVersion;

    @Builder.Default
    private Map<String, String> fieldMappings = new LinkedHashMap<>();

    @Builder.Default
    private boolean preserveOriginalPayload = true;

    @Builder.Default
    private boolean active = true;

    private String createdByUserId;

    private Instant createdAt;
}
