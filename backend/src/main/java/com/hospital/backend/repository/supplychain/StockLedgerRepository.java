package com.hospital.backend.repository.supplychain;

import com.hospital.backend.model.supplychain.StockLedgerEntry;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface StockLedgerRepository extends MongoRepository<StockLedgerEntry, String> {
    Optional<StockLedgerEntry> findByFacilityIdAndIdempotencyKey(String facilityId, String idempotencyKey);
    List<StockLedgerEntry> findByFacilityIdAndLocationIdOrderByOccurredAtDesc(String facilityId, String locationId);
    List<StockLedgerEntry> findByFacilityIdAndItemIdOrderByOccurredAtDesc(String facilityId, String itemId);
    List<StockLedgerEntry> findByFacilityIdOrderByOccurredAtDesc(String facilityId);
}
