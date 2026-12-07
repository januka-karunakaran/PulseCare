package com.hospital.backend.repository;

import com.hospital.backend.model.RadiologyReport;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface RadiologyReportRepository extends MongoRepository<RadiologyReport, String> {
}
