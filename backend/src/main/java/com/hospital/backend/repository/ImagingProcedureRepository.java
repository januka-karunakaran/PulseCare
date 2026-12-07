package com.hospital.backend.repository;

import com.hospital.backend.model.ImagingProcedureCatalog;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ImagingProcedureRepository extends MongoRepository<ImagingProcedureCatalog, String> {
    boolean existsByExamCode(String examCode);
}
