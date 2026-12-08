package com.hospital.backend.service.transport;

import com.hospital.backend.model.transport.AmbulanceVehicle;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AmbulanceDispatchAssignmentService {
    private final MongoTemplate mongoTemplate;

    public AmbulanceVehicle assignVehicleAtomically(String vehicleCode) {
        Query q = new Query(Criteria.where("vehicleCode").is(vehicleCode).and("status").is("AVAILABLE"));
        Update u = new Update().set("status", "ASSIGNED");
        AmbulanceVehicle assigned = mongoTemplate.findAndModify(
            q, u, FindAndModifyOptions.options().returnNew(true), AmbulanceVehicle.class
        );
        if (assigned == null) {
            throw new IllegalStateException("Vehicle not available for dispatch: " + vehicleCode);
        }
        return assigned;
    }
}
