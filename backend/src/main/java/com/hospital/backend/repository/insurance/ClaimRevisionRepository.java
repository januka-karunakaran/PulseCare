package com.hospital.backend.repository.insurance;

import com.hospital.backend.model.insurance.ClaimRevisionRecord;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ClaimRevisionRepository extends MongoRepository<ClaimRevisionRecord, String> {
    List<ClaimRevisionRecord> findByOriginalClaimNumber(String originalClaimNumber);
}
