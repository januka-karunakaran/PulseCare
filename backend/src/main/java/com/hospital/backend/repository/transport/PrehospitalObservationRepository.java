package com.hospital.backend.repository.transport;

import com.hospital.backend.model.transport.PrehospitalObservation;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface PrehospitalObservationRepository extends MongoRepository<PrehospitalObservation, String> {
    List<PrehospitalObservation> findByDispatchNumber(String dispatchNumber);
}
