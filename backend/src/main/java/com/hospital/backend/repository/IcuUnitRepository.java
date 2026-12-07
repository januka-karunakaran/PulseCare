package com.hospital.backend.repository;

import com.hospital.backend.model.IcuUnit;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface IcuUnitRepository extends MongoRepository<IcuUnit, String> {
    boolean existsBySiteIdAndUnitCode(String siteId, String unitCode);
}
