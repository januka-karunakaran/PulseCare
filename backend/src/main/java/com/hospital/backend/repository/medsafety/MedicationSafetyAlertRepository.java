package com.hospital.backend.repository.medsafety;

import com.hospital.backend.enums.medsafety.MedSafetyAlertStatus;
import com.hospital.backend.model.medsafety.MedicationSafetyAlert;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MedicationSafetyAlertRepository extends MongoRepository<MedicationSafetyAlert, String> {
    Optional<MedicationSafetyAlert> findByTriggerEventKey(String triggerEventKey);
    List<MedicationSafetyAlert> findByPatientIdOrderByCreatedAtDesc(String patientId);
    Page<MedicationSafetyAlert> findByStatusOrderByCreatedAtDesc(MedSafetyAlertStatus status, Pageable pageable);
}
