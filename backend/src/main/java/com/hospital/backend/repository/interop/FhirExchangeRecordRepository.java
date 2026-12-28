package com.hospital.backend.repository.interop;

import com.hospital.backend.model.interop.FhirExchangeRecord;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface FhirExchangeRecordRepository extends MongoRepository<FhirExchangeRecord, String> {
    Optional<FhirExchangeRecord> findBySourceOrganizationIdAndExternalResourceIdAndResourceType(
            String sourceOrganizationId,
            String externalResourceId,
            String resourceType
    );

    List<FhirExchangeRecord> findTop50ByOrderByOccurredAtDesc();
}
