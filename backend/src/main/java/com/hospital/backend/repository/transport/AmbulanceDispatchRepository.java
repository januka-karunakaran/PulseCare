package com.hospital.backend.repository.transport;

import com.hospital.backend.model.transport.AmbulanceDispatch;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface AmbulanceDispatchRepository extends MongoRepository<AmbulanceDispatch, String> {
    Optional<AmbulanceDispatch> findByDispatchNumber(String dispatchNumber);
}
