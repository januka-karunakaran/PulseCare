package com.hospital.backend.repository.interop;

import com.hospital.backend.enums.interop.MpiMatchStatus;
import com.hospital.backend.model.interop.MpiMatchCandidate;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface MpiMatchCandidateRepository extends MongoRepository<MpiMatchCandidate, String> {
    List<MpiMatchCandidate> findByStatusOrderByCreatedAtDesc(MpiMatchStatus status);
}
