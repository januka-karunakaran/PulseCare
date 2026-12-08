package com.hospital.backend.service.ehr;

import com.hospital.backend.dto.ehr.EhrSummaryProjectionDTO;
import com.hospital.backend.repository.ehr.EhrEncounterLinkRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class EhrSummaryProjectionService {
    private final EhrEncounterLinkRepository linkRepository;

    public EhrSummaryProjectionDTO projectSummary(String patientId) {
        long count = linkRepository.findByPatientIdOrderByOccurredAtUtcDesc(patientId, PageRequest.of(0, 1))
            .getTotalElements();
        String provenance = count > 0 ? "AUTHORITATIVE_PROJECTION" : "STALE_OR_UNAVAILABLE";
        return new EhrSummaryProjectionDTO(patientId, Instant.now(), provenance, count);
    }
}
