package com.hospital.backend.repository;

import com.hospital.backend.model.IntraopTimelineEvent;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface IntraopTimelineEventRepository extends MongoRepository<IntraopTimelineEvent, String> {
    Optional<IntraopTimelineEvent> findByIdempotencyKey(String idempotencyKey);
    List<IntraopTimelineEvent> findByCaseIdOrderByOccurredAtAsc(String caseId);
}
