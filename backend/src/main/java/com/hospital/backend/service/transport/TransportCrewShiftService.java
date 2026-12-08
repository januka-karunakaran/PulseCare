package com.hospital.backend.service.transport;

import com.hospital.backend.model.transport.TransportCrewShift;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TransportCrewShiftService {
    private final MongoTemplate mongoTemplate;

    public TransportCrewShift assignShiftAtomically(String staffId, String dispatchId) {
        Query q = new Query(Criteria.where("staffId").is(staffId).and("status").is("AVAILABLE"));
        Update u = new Update().set("status", "ASSIGNED").set("assignedDispatchId", dispatchId);
        TransportCrewShift assigned = mongoTemplate.findAndModify(
            q, u, FindAndModifyOptions.options().returnNew(true), TransportCrewShift.class
        );
        if (assigned == null) {
            throw new IllegalStateException("Crew member not available for dispatch: " + staffId);
        }
        return assigned;
    }
}
