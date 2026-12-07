package com.hospital.backend.repository.bloodbank;

import com.hospital.backend.model.bloodbank.BloodUnitReservation;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface BloodUnitReservationRepository extends MongoRepository<BloodUnitReservation, String> {
    Optional<BloodUnitReservation> findByUnitBarcodeAndActiveTrue(String unitBarcode);
}
