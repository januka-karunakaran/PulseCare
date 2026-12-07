package com.hospital.backend.service.bloodbank;

import com.hospital.backend.model.bloodbank.BloodUnit;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BloodUnitAtomicService {
    private final MongoTemplate mongoTemplate;

    public BloodUnit reserveAtomically(String unitBarcode, String patientId) {
        Query query = new Query(Criteria.where("unitBarcode").is(unitBarcode).and("status").is("AVAILABLE"));
        Update update = new Update().set("status", "RESERVED").set("attachedPatientId", patientId);
        BloodUnit reserved = mongoTemplate.findAndModify(
            query, update, FindAndModifyOptions.options().returnNew(true), BloodUnit.class
        );
        if (reserved == null) {
            throw new IllegalStateException("Unit not available for atomic reservation: " + unitBarcode);
        }
        return reserved;
    }
}
