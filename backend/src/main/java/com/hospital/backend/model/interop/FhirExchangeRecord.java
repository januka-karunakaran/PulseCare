package com.hospital.backend.model.interop;

import com.hospital.backend.enums.interop.ExchangeDirection;
import com.hospital.backend.enums.interop.FhirValidationOutcome;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.Map;

@Document(collection = "interop_fhir_exchange")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "interop_fhir_idemp_idx", def = "{'sourceOrganizationId': 1, 'externalResourceId': 1, 'resourceType': 1}"),
        @CompoundIndex(name = "interop_fhir_patient_idx", def = "{'patientId': 1, 'occurredAt': -1}")
})
public class FhirExchangeRecord {

    @Id
    private String id;

    private ExchangeDirection direction;

    private String sourceOrganizationId;

    private String externalResourceId;

    private String resourceType;

    private String patientId;

    private FhirValidationOutcome validationOutcome;

    private Map<String, Object> payload;

    private String actorUserId;

    private Instant occurredAt;
}
