package com.hospital.backend.model.finance;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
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
@Document(collection = "finance_journal_entries")
public class FinanceJournalEntry {
    @Id
    private String id;
    private String facilityId;
    private String periodCode;
    private String sourceType;
    private String sourceRefId;
    @Indexed(unique = true)
    private String idempotencyKey;
    @Builder.Default
    private String currency = "LKR";
    private List<JournalLine> lines;
    @Builder.Default
    private String status = "POSTED";
    private Instant postedAtUtc;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class JournalLine {
        private String accountCode;
        private BigDecimal debitLkr;
        private BigDecimal creditLkr;
    }
}
