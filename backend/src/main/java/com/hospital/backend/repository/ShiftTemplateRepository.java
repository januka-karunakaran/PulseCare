package com.hospital.backend.repository;

import com.hospital.backend.model.ShiftTemplate;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ShiftTemplateRepository extends MongoRepository<ShiftTemplate, String> {
    List<ShiftTemplate> findByDepartmentAndActive(String department, Boolean active);
    Optional<ShiftTemplate> findByDepartmentAndTemplateCode(String department, String templateCode);
}
