package com.hospital.backend.service;

import com.hospital.backend.enums.ChecklistType;
import com.hospital.backend.model.ClinicalChecklist;
import com.hospital.backend.repository.ClinicalChecklistRepository;
import com.hospital.backend.service.impl.ClinicalChecklistServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClinicalChecklistServiceTest {

    @Mock
    private ClinicalChecklistRepository checklistRepository;

    @Mock
    private ClinicalAuditService auditService;

    @InjectMocks
    private ClinicalChecklistServiceImpl checklistService;

    @Test
    void testToggleChecklistCompletion() {
        ClinicalChecklist cl = ClinicalChecklist.builder()
                .id("cl-1")
                .patientId("pat-1")
                .checklistType(ChecklistType.DISCHARGE)
                .items(Arrays.asList(
                        ClinicalChecklist.ChecklistItem.builder().code("MED_REC").label("Medication Reconciliation").checked(true).build(),
                        ClinicalChecklist.ChecklistItem.builder().code("BILL_CLR").label("Billing Clearance").checked(false).build()
                ))
                .completed(false)
                .build();

        when(checklistRepository.findById("cl-1")).thenReturn(Optional.of(cl));
        when(checklistRepository.save(any(ClinicalChecklist.class))).thenAnswer(i -> i.getArgument(0));

        ClinicalChecklist updated = checklistService.toggleItem("cl-1", "BILL_CLR", true, "nurse-1");
        assertThat(updated.isCompleted()).isTrue();
        assertThat(updated.getCompletedByUserId()).isEqualTo("nurse-1");
    }
}
