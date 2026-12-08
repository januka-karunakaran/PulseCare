package com.hospital.backend.service.transport;

import com.hospital.backend.model.transport.TransportJourneyEvent;
import com.hospital.backend.repository.transport.TransportJourneyEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TransportJourneyEventService {
    private final TransportJourneyEventRepository eventRepository;

    public TransportJourneyEvent appendMilestone(TransportJourneyEvent event) {
        event.setImmutable(true);
        return eventRepository.save(event);
    }
}
