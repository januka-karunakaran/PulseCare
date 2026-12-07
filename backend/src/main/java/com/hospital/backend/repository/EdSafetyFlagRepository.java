package com.hospital.backend.repository;

import com.hospital.backend.model.EdSafetyFlag;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface EdSafetyFlagRepository extends MongoRepository<EdSafetyFlag, String> {
    List<EdSafetyFlag> findByVisitIdAndClosedFalse(String visitId);
}
