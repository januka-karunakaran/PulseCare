package com.hospital.backend.repository.bloodbank;

import com.hospital.backend.model.bloodbank.TransfusionReactionIncident;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface TransfusionReactionIncidentRepository extends MongoRepository<TransfusionReactionIncident, String> {
    List<TransfusionReactionIncident> findByUnitBarcode(String unitBarcode);
}
