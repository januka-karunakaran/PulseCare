package com.hospital.backend.repository.supplychain;

import com.hospital.backend.model.supplychain.DepartmentStockReturn;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface DepartmentStockReturnRepository extends MongoRepository<DepartmentStockReturn, String> {
    List<DepartmentStockReturn> findByFacilityIdOrderByReturnedAtDesc(String facilityId);
}
