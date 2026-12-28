package com.hospital.backend.model.interop;

import com.hospital.backend.enums.interop.ExchangeDirection;
import com.hospital.backend.enums.interop.IntegrationTransactionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "interop_hl7_messages")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "interop_hl7_org_ctrl_idx", def = "{'sourceOrganizationId': 1, 'messageControlId': 1}")
})
public class Hl7MessageRecord {

    @Id
    private String id;

    private ExchangeDirection direction;

    private String sourceOrganizationId;

    private String messageControlId;

    private String messageType;

    private String hl7Version;

    private String patientIdentifier;

    private IntegrationTransactionStatus status;

    private String rawPayload;

    private String errorMessage;

    private Instant processedAt;
}
