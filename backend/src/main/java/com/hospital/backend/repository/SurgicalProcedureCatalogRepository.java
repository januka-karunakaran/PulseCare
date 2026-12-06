package com.hospital.backend.repository;

import com.hospital.backend.model.SurgicalProcedureCatalog;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface SurgicalProcedureCatalogRepository extends MongoRepository<SurgicalProcedureCatalog, String> {
    Optional<SurgicalProcedureCatalog> findByProcedureCode(String procedureCode);
}
