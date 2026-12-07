package com.hospital.backend.repository;

import com.hospital.backend.model.IcuRapidResponseEvent;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface IcuRapidResponseRepository extends MongoRepository<IcuRapidResponseEvent, String> {
}
