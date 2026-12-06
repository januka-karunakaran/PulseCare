package com.hospital.backend.service;

import com.hospital.backend.enums.IntraopEventType;
import com.hospital.backend.model.IntraopTimelineEvent;

import java.util.List;

public interface IntraopTimelineService {
    IntraopTimelineEvent appendEvent(String caseId, IntraopEventType eventType, String notes, String idempotencyKey, String actorId);
    List<IntraopTimelineEvent> getTimeline(String caseId);
}
