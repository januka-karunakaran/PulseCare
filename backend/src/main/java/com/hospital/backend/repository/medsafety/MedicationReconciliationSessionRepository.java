package com.hospital.backend.repository.medsafety;

import com.hospital.backend.model.medsafety.MedicationReconciliationSession;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MedicationReconciliationSessionRepository extends MongoRepository<MedicationReconciliationSession, String> {
    List<MedicationReconciliationSession> findByPatientIdOrderByInitiatedAtDesc(String patientId);
}
