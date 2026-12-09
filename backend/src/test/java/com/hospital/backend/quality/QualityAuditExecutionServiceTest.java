package com.hospital.backend.quality;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.quality.QualityAuditExecution;
import com.hospital.backend.repository.quality.QualityAuditExecutionRepository;
import com.hospital.backend.service.quality.QualityAuditExecutionService;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class QualityAuditExecutionServiceTest {

    @Test
    void requiresApproverForAuditPublication() {
        QualityAuditExecutionRepository repo = mock(QualityAuditExecutionRepository.class);
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(repo.findById("aud-1")).thenReturn(Optional.of(QualityAuditExecution.builder().id("aud-1").build()));

        QualityAuditExecutionService service = new QualityAuditExecutionService(repo);
        assertThrows(SecurityException.class, () -> service.publishAudit("aud-1", ""));
        assertEquals("PUBLISHED", service.publishAudit("aud-1", "q-dir").getStatus());
    }
}
