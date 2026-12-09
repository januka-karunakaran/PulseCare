package com.hospital.backend.model.portal;

import java.math.BigDecimal;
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
@Document(collection = "teleconsultation_service_catalog")
public class TeleconsultationServiceCatalogItem {
    @Id
    private String id;
    @Indexed(unique = true)
    private String serviceCode;
    private String specialty;
    private BigDecimal feeLkr;
    @Builder.Default
    private boolean active = true;
    private String suitabilityPolicy;
    @Builder.Default
    private String emergencyDisclaimer = "NOT for emergencies. Call local emergency services or visit ED.";
}
