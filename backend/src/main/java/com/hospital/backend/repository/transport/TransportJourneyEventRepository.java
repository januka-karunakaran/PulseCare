package com.hospital.backend.repository.transport;

import com.hospital.backend.model.transport.TransportJourneyEvent;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface TransportJourneyEventRepository extends MongoRepository<TransportJourneyEvent, String> {
    List<TransportJourneyEvent> findByDispatchNumberOrderByRecordedAtUtcAsc(String dispatchNumber);
}
