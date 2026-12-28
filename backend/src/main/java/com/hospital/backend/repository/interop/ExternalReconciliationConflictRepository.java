package com.hospital.backend.repository.interop;

import com.hospital.backend.model.interop.ExternalReconciliationConflict;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ExternalReconciliationConflictRepository extends MongoRepository<ExternalReconciliationConflict, String> {
    List<ExternalReconciliationConflict> findByStatusOrderByDetectedAtDesc(String status);
    List<ExternalReconciliationConflict> findByPatientIdOrderByDetectedAtDesc(String patientId);
}
