package com.hospital.backend.quality;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

import com.hospital.backend.model.quality.QualityAuditTemplate;
import com.hospital.backend.repository.quality.QualityAuditTemplateRepository;
import com.hospital.backend.service.quality.QualityAuditTemplateService;
import org.junit.jupiter.api.Test;

class QualityAuditTemplateServiceTest {

    @Test
    void blocksModificationOfLockedHistoricalTemplate() {
        QualityAuditTemplateService service = new QualityAuditTemplateService(mock(QualityAuditTemplateRepository.class));
        QualityAuditTemplate locked = QualityAuditTemplate.builder()
                .id("tpl-1")
                .version(1)
                .lockedByCompletedAudits(true)
                .build();
        assertThrows(IllegalStateException.class, () -> service.updateTemplate(locked));
    }
}
