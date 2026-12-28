package com.hospital.backend.model.interop;

import com.hospital.backend.enums.interop.ExchangeDirection;
import com.hospital.backend.enums.interop.IntegrationTransactionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "interop_transactions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "interop_tx_status_idx", def = "{'status': 1, 'startedAt': -1}")
})
public class IntegrationTransaction {

    @Id
    private String id;

    @Indexed(unique = true)
    private String correlationId;

    @Indexed(unique = true, sparse = true)
    private String idempotencyKey;

    private ExchangeDirection direction;

    private String standard; // FHIR_R4, HL7_V2

    private String sourceOrganizationId;

    private String destinationEndpointId;

    private String resourceType;

    private IntegrationTransactionStatus status;

    @Builder.Default
    private int attemptCount = 1;

    private String errorMessage;

    private Instant startedAt;

    private Instant completedAt;

    @Version
    private Long version;
}
