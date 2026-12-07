package com.hospital.backend.repository;

import com.hospital.backend.model.IcuRespiratoryRecord;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface IcuRespiratoryRepository extends MongoRepository<IcuRespiratoryRecord, String> {
}
