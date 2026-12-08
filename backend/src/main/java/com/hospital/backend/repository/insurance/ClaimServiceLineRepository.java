package com.hospital.backend.repository.insurance;

import com.hospital.backend.model.insurance.ClaimServiceLine;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ClaimServiceLineRepository extends MongoRepository<ClaimServiceLine, String> {
    List<ClaimServiceLine> findByClaimNumber(String claimNumber);
}
