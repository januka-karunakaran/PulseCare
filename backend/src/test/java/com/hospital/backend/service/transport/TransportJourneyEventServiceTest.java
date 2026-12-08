package com.hospital.backend.service.transport;

import com.hospital.backend.model.transport.TransportJourneyEvent;
import com.hospital.backend.repository.transport.TransportJourneyEventRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransportJourneyEventServiceTest {
    @Mock
    private TransportJourneyEventRepository eventRepository;

    @InjectMocks
    private TransportJourneyEventService service;

    @Test
    void appendsImmutableMilestone() {
        TransportJourneyEvent ev = new TransportJourneyEvent();
        ev.setDispatchNumber("DISP-1");
        ev.setMilestone("EN_ROUTE");
        when(eventRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        assertTrue(service.appendMilestone(ev).isImmutable());
    }
}
