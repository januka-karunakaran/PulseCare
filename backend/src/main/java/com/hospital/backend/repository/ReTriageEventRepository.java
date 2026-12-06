package com.hospital.backend.repository;

import com.hospital.backend.model.ReTriageEvent;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ReTriageEventRepository extends MongoRepository<ReTriageEvent, String> {
    List<ReTriageEvent> findByVisitIdOrderByOccurredAtAsc(String visitId);
}
