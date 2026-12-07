package com.hospital.backend.repository;

import com.hospital.backend.model.IcuLineDrainEvent;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface IcuLineDrainRepository extends MongoRepository<IcuLineDrainEvent, String> {
}
