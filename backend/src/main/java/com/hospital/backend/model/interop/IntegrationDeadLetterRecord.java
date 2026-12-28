package com.hospital.backend.model.interop;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "interop_dead_letters")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IntegrationDeadLetterRecord {

    @Id
    private String id;

    private String transactionId;

    private String correlationId;

    private String standard;

    private String resourceType;

    private String errorMessage;

    private int attemptCount;

    @Builder.Default
    private boolean replayed = false;

    private String replayedByUserId;

    private Instant replayedAt;

    private Instant deadLetteredAt;

    @Version
    private Long version;
}
