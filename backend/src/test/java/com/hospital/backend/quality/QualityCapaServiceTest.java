package com.hospital.backend.quality;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.quality.QualityCapaAction;
import com.hospital.backend.repository.quality.QualityCapaActionRepository;
import com.hospital.backend.service.quality.QualityCapaService;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class QualityCapaServiceTest {

    @Test
    void blocksClosureWithoutEvidenceAndEffectivenessReview() {
        QualityCapaActionRepository repo = mock(QualityCapaActionRepository.class);
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        QualityCapaAction capa = QualityCapaAction.builder().id("capa-1").build();
        when(repo.findById("capa-1")).thenReturn(Optional.of(capa));

        QualityCapaService service = new QualityCapaService(repo);
        assertThrows(IllegalStateException.class, () -> service.closeCapa("capa-1"));

        capa.setCompletionEvidenceRef("EVD-001");
        assertThrows(IllegalStateException.class, () -> service.closeCapa("capa-1"));

        capa.setEffectivenessVerified(true);
        assertEquals("CLOSED", service.closeCapa("capa-1").getStatus());
    }
}
