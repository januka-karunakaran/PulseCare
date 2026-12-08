package com.hospital.backend.service.ehr;

import com.hospital.backend.dto.ehr.EhrSummaryProjectionDTO;
import com.hospital.backend.repository.ehr.EhrEncounterLinkRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EhrSummaryProjectionServiceTest {
    @Mock
    private EhrEncounterLinkRepository linkRepository;

    @InjectMocks
    private EhrSummaryProjectionService service;

    @Test
    void labelsEmptyProjectionAsStaleOrUnavailable() {
        when(linkRepository.findByPatientIdOrderByOccurredAtUtcDesc("PAT-1", PageRequest.of(0, 1)))
            .thenReturn(Page.empty());
        EhrSummaryProjectionDTO dto = service.projectSummary("PAT-1");
        assertEquals("STALE_OR_UNAVAILABLE", dto.provenanceStatus());
    }
}
