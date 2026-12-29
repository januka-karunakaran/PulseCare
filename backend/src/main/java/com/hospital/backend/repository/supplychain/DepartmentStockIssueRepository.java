package com.hospital.backend.repository.supplychain;

import com.hospital.backend.model.supplychain.DepartmentStockIssue;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface DepartmentStockIssueRepository extends MongoRepository<DepartmentStockIssue, String> {
    List<DepartmentStockIssue> findByFacilityIdOrderByIssuedAtDesc(String facilityId);
    List<DepartmentStockIssue> findByFacilityIdAndRequestingDepartmentOrderByIssuedAtDesc(String facilityId, String department);
}
