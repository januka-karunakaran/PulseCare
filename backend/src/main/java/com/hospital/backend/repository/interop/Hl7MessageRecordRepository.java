package com.hospital.backend.repository.interop;

import com.hospital.backend.model.interop.Hl7MessageRecord;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface Hl7MessageRecordRepository extends MongoRepository<Hl7MessageRecord, String> {
    Optional<Hl7MessageRecord> findBySourceOrganizationIdAndMessageControlId(String orgId, String controlId);
    List<Hl7MessageRecord> findTop50ByOrderByProcessedAtDesc();
}
