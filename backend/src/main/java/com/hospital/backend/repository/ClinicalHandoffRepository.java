package com.hospital.backend.repository;

import com.hospital.backend.enums.HandoffStatus;
import com.hospital.backend.model.ClinicalHandoff;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClinicalHandoffRepository extends MongoRepository<ClinicalHandoff, String> {
    Page<ClinicalHandoff> findByToUserIdAndStatus(String toUserId, HandoffStatus status, Pageable pageable);
    List<ClinicalHandoff> findByPatientIdOrderByCreatedAtDesc(String patientId);
}
