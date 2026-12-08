package com.hospital.backend.service.ehr;

import com.hospital.backend.repository.ehr.EhrEncounterLinkRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EhrEncounterTimelineServiceTest {
    @Mock
    private EhrEncounterLinkRepository linkRepository;

    @InjectMocks
    private EhrEncounterTimelineService service;

    @Test
    void enforcesBoundedPagination() {
        when(linkRepository.findByPatientIdOrderByOccurredAtUtcDesc("PAT-1", PageRequest.of(0, 50)))
            .thenReturn(Page.empty());
        service.getTimeline("PAT-1", 0, 500);
        verify(linkRepository).findByPatientIdOrderByOccurredAtUtcDesc("PAT-1", PageRequest.of(0, 50));
    }
}
