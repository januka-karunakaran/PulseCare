package com.hospital.backend.repository.interop;

import com.hospital.backend.model.interop.PatientIdentityMergeRequest;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface PatientIdentityMergeRequestRepository extends MongoRepository<PatientIdentityMergeRequest, String> {
    List<PatientIdentityMergeRequest> findByStatusOrderByRequestedAtDesc(String status);
}
