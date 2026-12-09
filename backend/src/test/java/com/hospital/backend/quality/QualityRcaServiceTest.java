package com.hospital.backend.quality;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.quality.QualityRootCauseAnalysis;
import com.hospital.backend.repository.quality.QualityRootCauseAnalysisRepository;
import com.hospital.backend.service.quality.QualityRcaService;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class QualityRcaServiceTest {

    @Test
    void preservesApprovedRcaAsImmutable() {
        QualityRootCauseAnalysisRepository repo = mock(QualityRootCauseAnalysisRepository.class);
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        QualityRootCauseAnalysis rca = QualityRootCauseAnalysis.builder().id("rca-1").build();
        when(repo.findById("rca-1")).thenReturn(Optional.of(rca));

        QualityRcaService service = new QualityRcaService(repo);
        assertEquals("APPROVED", service.approveRca("rca-1", "q-lead").getStatus());
        assertThrows(IllegalStateException.class, () -> service.approveRca("rca-1", "q-lead"));
    }
}
