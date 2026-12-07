package com.hospital.backend.repository.bloodbank;

import com.hospital.backend.model.bloodbank.BloodCollectionEvent;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface BloodCollectionEventRepository extends MongoRepository<BloodCollectionEvent, String> {
    Optional<BloodCollectionEvent> findByCollectionId(String collectionId);
}
