package com.hospital.backend.quality;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.quality.SafetyIncidentReport;
import com.hospital.backend.repository.quality.SafetyIncidentReportRepository;
import com.hospital.backend.service.quality.SafetyIncidentService;
import org.junit.jupiter.api.Test;

class SafetyIncidentServiceTest {

    @Test
    void submitsIncidentWithSubmittedStatus() {
        SafetyIncidentReportRepository repo = mock(SafetyIncidentReportRepository.class);
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        SafetyIncidentService service = new SafetyIncidentService(repo);

        SafetyIncidentReport saved = service.submit(SafetyIncidentReport.builder().category("FALL").build());
        assertEquals("SUBMITTED", saved.getStatus());
    }
}
