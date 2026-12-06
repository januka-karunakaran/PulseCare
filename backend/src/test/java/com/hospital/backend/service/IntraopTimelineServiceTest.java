package com.hospital.backend.service;

import com.hospital.backend.enums.IntraopEventType;
import com.hospital.backend.enums.SurgicalSafetyPhase;
import com.hospital.backend.model.IntraopTimelineEvent;
import com.hospital.backend.repository.IntraopTimelineEventRepository;
import com.hospital.backend.service.impl.IntraopTimelineServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IntraopTimelineServiceTest {

    @Mock
    private IntraopTimelineEventRepository eventRepository;
    @Mock
    private SurgicalSafetyChecklistService checklistService;

    @InjectMocks
    private IntraopTimelineServiceImpl timelineService;

    @Test
    void appendEvent_blocksIncisionWithoutTimeOut() {
        when(checklistService.isPhaseCompleted("c1", SurgicalSafetyPhase.TIME_OUT)).thenReturn(false);

        assertThrows(IllegalStateException.class, () ->
                timelineService.appendEvent("c1", IntraopEventType.INCISION, "start", null, "doc1"));
        verify(eventRepository, never()).save(any());
    }

    @Test
    void appendEvent_returnsExistingOnDuplicateIdempotencyKey() {
        IntraopTimelineEvent existing = IntraopTimelineEvent.builder().id("ev1").build();
        when(eventRepository.findByIdempotencyKey("k1")).thenReturn(Optional.of(existing));

        IntraopTimelineEvent res = timelineService.appendEvent("c1", IntraopEventType.ARRIVED_IN_OR, null, "k1", "nurse1");
        assertEquals("ev1", res.getId());
        verify(eventRepository, never()).save(any());
    }
}
