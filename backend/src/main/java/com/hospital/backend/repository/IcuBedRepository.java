package com.hospital.backend.repository;

import com.hospital.backend.model.IcuBed;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface IcuBedRepository extends MongoRepository<IcuBed, String> {
    boolean existsBySiteIdAndUnitCodeAndBedCode(String siteId, String unitCode, String bedCode);
}
