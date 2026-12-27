package com.hospital.backend.repository.cdss;

import com.hospital.backend.enums.cdss.CdssRiskLevel;
import com.hospital.backend.model.cdss.ClinicalRiskAssessment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClinicalRiskAssessmentRepository extends MongoRepository<ClinicalRiskAssessment, String> {
    List<ClinicalRiskAssessment> findByPatientIdOrderByAssessedAtDesc(String patientId);
    Page<ClinicalRiskAssessment> findByRiskLevelOrderByAssessedAtDesc(CdssRiskLevel riskLevel, Pageable pageable);
    Page<ClinicalRiskAssessment> findByDepartmentOrderByAssessedAtDesc(String department, Pageable pageable);
}
