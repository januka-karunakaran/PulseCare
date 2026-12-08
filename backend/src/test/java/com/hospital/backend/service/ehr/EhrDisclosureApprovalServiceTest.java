package com.hospital.backend.service.ehr;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EhrDisclosureApprovalServiceTest {
    @Mock
    private EhrConsentDirectiveService consentService;

    @InjectMocks
    private EhrDisclosureApprovalService service;

    @Test
    void blocksDisclosureWithoutConsentOrMakerChecker() {
        when(consentService.isSharingPermitted("PAT-1")).thenReturn(false);
        assertThrows(SecurityException.class, () -> service.approveDisclosure("PAT-1", "U-1", "U-2"));

        when(consentService.isSharingPermitted("PAT-1")).thenReturn(true);
        assertThrows(SecurityException.class, () -> service.approveDisclosure("PAT-1", "U-1", "U-1"));
    }
}
