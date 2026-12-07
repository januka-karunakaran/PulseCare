package com.hospital.backend.repository.bloodbank;

import com.hospital.backend.model.bloodbank.BedsideTransfusionChecklist;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface BedsideTransfusionChecklistRepository extends MongoRepository<BedsideTransfusionChecklist, String> {
    Optional<BedsideTransfusionChecklist> findTopByUnitBarcodeAndPatientIdOrderByCheckedAtUtcDesc(String unitBarcode, String patientId);
}
