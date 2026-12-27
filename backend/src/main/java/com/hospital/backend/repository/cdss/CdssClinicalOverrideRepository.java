package com.hospital.backend.repository.cdss;

import com.hospital.backend.model.cdss.CdssClinicalOverride;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CdssClinicalOverrideRepository extends MongoRepository<CdssClinicalOverride, String> {
    List<CdssClinicalOverride> findByAlertIdOrderByOverriddenAtDesc(String alertId);
}
