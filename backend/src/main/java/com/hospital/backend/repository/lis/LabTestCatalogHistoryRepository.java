package com.hospital.backend.repository.lis;

import com.hospital.backend.model.lis.LabTestCatalogHistory;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface LabTestCatalogHistoryRepository extends MongoRepository<LabTestCatalogHistory, String> {
    List<LabTestCatalogHistory> findByTestDefinitionIdOrderByChangedAtDesc(String testDefinitionId);
}
