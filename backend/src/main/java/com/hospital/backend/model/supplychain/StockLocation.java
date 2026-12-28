package com.hospital.backend.model.supplychain;

import com.hospital.backend.enums.supplychain.LocationType;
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
import java.util.ArrayList;
import java.util.List;

@Document(collection = "sc_locations")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "sc_loc_tenant_code_uidx", def = "{'facilityId': 1, 'code': 1}", unique = true),
        @CompoundIndex(name = "sc_loc_dept_idx", def = "{'facilityId': 1, 'department': 1}")
})
public class StockLocation {
    @Id
    private String id;
    @Builder.Default
    private String facilityId = "DEFAULT";
    private String code;
    private String name;
    private LocationType locationType;
    private String department;
    private String parentLocationId;
    @Builder.Default
    private List<String> allowedRoles = new ArrayList<>();
    @Builder.Default
    private boolean active = true;
    private Instant createdAt;
    private Instant updatedAt;
    @Version
    private Long version;
}
