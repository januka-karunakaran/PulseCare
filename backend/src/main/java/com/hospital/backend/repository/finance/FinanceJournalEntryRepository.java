package com.hospital.backend.repository.finance;

import com.hospital.backend.model.finance.FinanceJournalEntry;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface FinanceJournalEntryRepository extends MongoRepository<FinanceJournalEntry, String> {
    Optional<FinanceJournalEntry> findByIdempotencyKey(String idempotencyKey);
}
