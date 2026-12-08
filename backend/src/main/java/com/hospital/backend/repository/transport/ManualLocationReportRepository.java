package com.hospital.backend.repository.transport;

import com.hospital.backend.model.transport.ManualLocationReport;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface ManualLocationReportRepository extends MongoRepository<ManualLocationReport, String> {
    Optional<ManualLocationReport> findTopByDispatchNumberOrderByObservedAtUtcDesc(String dispatchNumber);
}
