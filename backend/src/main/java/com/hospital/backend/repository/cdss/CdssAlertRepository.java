package com.hospital.backend.repository.cdss;

import com.hospital.backend.enums.cdss.CdssAlertStatus;
import com.hospital.backend.model.cdss.CdssAlert;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CdssAlertRepository extends MongoRepository<CdssAlert, String> {
    Optional<CdssAlert> findByTriggerEventKey(String triggerEventKey);
    List<CdssAlert> findByPatientIdOrderByCreatedAtDesc(String patientId);
    Page<CdssAlert> findByStatusOrderByCreatedAtDesc(CdssAlertStatus status, Pageable pageable);
    Page<CdssAlert> findByDepartmentAndStatusOrderByCreatedAtDesc(String department, CdssAlertStatus status, Pageable pageable);
}
