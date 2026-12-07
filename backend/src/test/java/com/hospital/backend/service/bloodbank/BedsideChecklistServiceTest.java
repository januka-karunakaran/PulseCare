package com.hospital.backend.service.bloodbank;

import com.hospital.backend.model.bloodbank.BedsideTransfusionChecklist;
import com.hospital.backend.repository.bloodbank.BedsideTransfusionChecklistRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class BedsideChecklistServiceTest {
    @Mock
    private BedsideTransfusionChecklistRepository checklistRepository;

    @InjectMocks
    private BedsideChecklistService service;

    @Test
    void blocksStartOnFailedChecklist() {
        BedsideTransfusionChecklist c = new BedsideTransfusionChecklist();
        c.setPolicyVersion("SOP-2026-v1");
        c.setVerifierOne("NURSE-1");
        c.setVerifierTwo("NURSE-2");
        c.setIdentityMatched(false);
        c.setProductMatched(true);

        assertThrows(IllegalStateException.class, () -> service.recordChecklist(c));
    }
}
