package com.hospital.backend.repository.lis;

import com.hospital.backend.enums.lis.LisCriticalAlertStatus;
import com.hospital.backend.model.lis.CriticalResultAlert;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface CriticalResultAlertRepository extends MongoRepository<CriticalResultAlert, String> {
    Optional<CriticalResultAlert> findByLabResultId(String labResultId);
    List<CriticalResultAlert> findByStatusInOrderByCreatedAtDesc(List<LisCriticalAlertStatus> statuses);
    List<CriticalResultAlert> findByPatientIdOrderByCreatedAtDesc(String patientId);
}
