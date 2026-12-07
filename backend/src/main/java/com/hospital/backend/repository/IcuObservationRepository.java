package com.hospital.backend.repository;

import com.hospital.backend.model.IcuObservation;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface IcuObservationRepository extends MongoRepository<IcuObservation, String> {
    List<IcuObservation> findByEncounterIdOrderByCollectedAtAsc(String encounterId);
}
