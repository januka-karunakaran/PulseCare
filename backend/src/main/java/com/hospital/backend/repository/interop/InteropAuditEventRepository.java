package com.hospital.backend.repository.interop;

import com.hospital.backend.model.interop.InteropAuditEvent;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface InteropAuditEventRepository extends MongoRepository<InteropAuditEvent, String> {
    List<InteropAuditEvent> findTop100ByOrderByOccurredAtDesc();
}
