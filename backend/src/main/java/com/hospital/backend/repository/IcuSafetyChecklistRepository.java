package com.hospital.backend.repository;

import com.hospital.backend.model.IcuSafetyChecklist;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface IcuSafetyChecklistRepository extends MongoRepository<IcuSafetyChecklist, String> {
}
