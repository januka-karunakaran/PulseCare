package com.hospital.backend.model.cssd;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "cssd_instrument_trays")
public class CssdInstrumentTray {
    @Id
    private String id;
    @Indexed(unique = true)
    private String trayCode;
    private String facilityId;
    @Builder.Default
    private String processingStatus = "DIRTY_COLLECTED";
    @Builder.Default
    private String serviceabilityStatus = "SERVICEABLE";
}
