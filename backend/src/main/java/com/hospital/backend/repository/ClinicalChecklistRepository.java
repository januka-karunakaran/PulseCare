package com.hospital.backend.repository;

import com.hospital.backend.enums.ChecklistType;
import com.hospital.backend.model.ClinicalChecklist;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClinicalChecklistRepository extends MongoRepository<ClinicalChecklist, String> {
    List<ClinicalChecklist> findByPatientId(String patientId);
    List<ClinicalChecklist> findByPatientIdAndChecklistType(String patientId, ChecklistType checklistType);
}
