package com.hospital.backend.service;

import com.hospital.backend.enums.SurgicalSafetyPhase;
import com.hospital.backend.model.SurgicalSafetyChecklist;
import com.hospital.backend.repository.SurgicalSafetyChecklistRepository;
import com.hospital.backend.service.impl.SurgicalSafetyChecklistServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SurgicalSafetyChecklistServiceTest {

    @Mock
    private SurgicalSafetyChecklistRepository checklistRepository;

    @InjectMocks
    private SurgicalSafetyChecklistServiceImpl checklistService;

    @Test
    void signPhase_rejectsEmptyItems() {
        assertThrows(IllegalArgumentException.class, () ->
                checklistService.signPhase("c1", SurgicalSafetyPhase.SIGN_IN, "v1", Collections.emptyList(), "nurse1"));
    }

    @Test
    void signPhase_idempotentWhenAlreadyCompleted() {
        SurgicalSafetyChecklist existing = SurgicalSafetyChecklist.builder()
                .id("chk1").caseId("c1").phase(SurgicalSafetyPhase.TIME_OUT).completed(true).build();
        when(checklistRepository.findByCaseIdAndPhase("c1", SurgicalSafetyPhase.TIME_OUT))
                .thenReturn(Optional.of(existing));

        SurgicalSafetyChecklist res = checklistService.signPhase("c1", SurgicalSafetyPhase.TIME_OUT, "v1", List.of("item1"), "doc1");
        assertEquals("chk1", res.getId());
        verify(checklistRepository, never()).save(any());
    }
}
