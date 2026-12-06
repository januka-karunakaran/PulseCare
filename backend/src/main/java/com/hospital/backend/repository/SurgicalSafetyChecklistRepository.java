package com.hospital.backend.repository;

import com.hospital.backend.enums.SurgicalSafetyPhase;
import com.hospital.backend.model.SurgicalSafetyChecklist;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface SurgicalSafetyChecklistRepository extends MongoRepository<SurgicalSafetyChecklist, String> {
    Optional<SurgicalSafetyChecklist> findByCaseIdAndPhase(String caseId, SurgicalSafetyPhase phase);
}
