package com.hospital.backend.repository.quality;

import com.hospital.backend.model.quality.SafetyIncidentReport;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface SafetyIncidentReportRepository extends MongoRepository<SafetyIncidentReport, String> {
    List<SafetyIncidentReport> findByFacilityId(String facilityId);
}
