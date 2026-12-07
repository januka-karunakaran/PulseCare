package com.hospital.backend.repository;

import com.hospital.backend.model.RadiologyCriticalFinding;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface RadiologyCriticalFindingRepository extends MongoRepository<RadiologyCriticalFinding, String> {
    Optional<RadiologyCriticalFinding> findByReportId(String reportId);
}
