package com.hospital.backend.service.ehr;

import com.hospital.backend.model.ehr.EhrEncounterLink;
import com.hospital.backend.repository.ehr.EhrEncounterLinkRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EhrEncounterTimelineService {
    private final EhrEncounterLinkRepository linkRepository;

    public Page<EhrEncounterLink> getTimeline(String patientId, int page, int size) {
        int boundedSize = Math.min(Math.max(size, 1), 50);
        return linkRepository.findByPatientIdOrderByOccurredAtUtcDesc(patientId, PageRequest.of(page, boundedSize));
    }
}
