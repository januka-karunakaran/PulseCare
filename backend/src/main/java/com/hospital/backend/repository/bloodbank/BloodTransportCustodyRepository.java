package com.hospital.backend.repository.bloodbank;

import com.hospital.backend.model.bloodbank.BloodTransportCustody;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface BloodTransportCustodyRepository extends MongoRepository<BloodTransportCustody, String> {
    List<BloodTransportCustody> findByUnitBarcode(String unitBarcode);
}
