package com.hospital.backend.service.impl;

import com.hospital.backend.enums.IntraopEventType;
import com.hospital.backend.enums.SurgicalSafetyPhase;
import com.hospital.backend.model.IntraopTimelineEvent;
import com.hospital.backend.repository.IntraopTimelineEventRepository;
import com.hospital.backend.service.IntraopTimelineService;
import com.hospital.backend.service.SurgicalSafetyChecklistService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class IntraopTimelineServiceImpl implements IntraopTimelineService {

    private final IntraopTimelineEventRepository eventRepository;
    private final SurgicalSafetyChecklistService checklistService;

    @Override
    @Transactional
    public IntraopTimelineEvent appendEvent(String caseId, IntraopEventType eventType, String notes, String idempotencyKey, String actorId) {
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            var existing = eventRepository.findByIdempotencyKey(idempotencyKey);
            if (existing.isPresent()) {
                return existing.get();
            }
        }
        if (eventType == IntraopEventType.INCISION && !checklistService.isPhaseCompleted(caseId, SurgicalSafetyPhase.TIME_OUT)) {
            throw new IllegalStateException("Cannot record INCISION before TIME_OUT checklist is completed");
        }
        if (eventType == IntraopEventType.THEATRE_EXIT && !checklistService.isPhaseCompleted(caseId, SurgicalSafetyPhase.SIGN_OUT)) {
            throw new IllegalStateException("Cannot record THEATRE_EXIT before SIGN_OUT checklist is completed");
        }
        IntraopTimelineEvent event = IntraopTimelineEvent.builder()
                .caseId(caseId)
                .eventType(eventType)
                .notes(notes)
                .idempotencyKey(idempotencyKey)
                .actorId(actorId)
                .occurredAt(Instant.now())
                .build();
        return eventRepository.save(event);
    }

    @Override
    public List<IntraopTimelineEvent> getTimeline(String caseId) {
        return eventRepository.findByCaseIdOrderByOccurredAtAsc(caseId);
    }
}
