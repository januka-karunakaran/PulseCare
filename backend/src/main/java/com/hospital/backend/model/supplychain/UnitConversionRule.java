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

import java.math.BigDecimal;
import java.time.Instant;

@Document(collection = "sc_unit_conversions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "sc_conv_pair_uidx", def = "{'facilityId': 1, 'fromUnitCode': 1, 'toUnitCode': 1}", unique = true)
})
public class UnitConversionRule {
    @Id
    private String id;
    @Builder.Default
    private String facilityId = "DEFAULT";
    private String fromUnitCode;
    private String toUnitCode;
    private BigDecimal conversionFactor;
    @Builder.Default
    private boolean active = true;
    private Instant createdAt;
    @Version
    private Long version;
}
