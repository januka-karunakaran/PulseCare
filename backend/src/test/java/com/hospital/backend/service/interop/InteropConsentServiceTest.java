package com.hospital.backend.service.interop;

import com.hospital.backend.enums.Role;
import com.hospital.backend.model.User;
import com.hospital.backend.model.interop.InteropConsentDecision;
import com.hospital.backend.repository.interop.InteropConsentDecisionRepository;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.ClinicalAuditService;
import com.hospital.backend.service.ehr.EhrConsentDirectiveService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InteropConsentServiceTest {

    @Mock private EhrConsentDirectiveService ehrConsentService;
    @Mock private InteropConsentDecisionRepository decisionRepository;
    @Mock private AuthorizationService authz;
    @Mock private ClinicalAuditService auditService;

    @InjectMocks
    private InteropConsentService service;

    @Test
    void evaluateAndRecord_recordsPermittedAndDeniedDecisions() {
        when(authz.getCurrentUser()).thenReturn(User.builder().id("doc-1").role(Role.DOCTOR).build());
        when(decisionRepository.save(any(InteropConsentDecision.class))).thenAnswer(inv -> inv.getArgument(0));

        when(ehrConsentService.isSharingPermitted("pat-1")).thenReturn(false);
        InteropConsentDecision denied = service.evaluateAndRecord("pat-1", "SHARING", "ORG-1");
        assertFalse(denied.isPermitted());
        assertEquals("NO_ACTIVE_DIRECTIVE", denied.getBasis());

        when(ehrConsentService.isSharingPermitted("pat-1")).thenReturn(true);
        InteropConsentDecision permitted = service.evaluateAndRecord("pat-1", "SHARING", "ORG-1");
        assertTrue(permitted.isPermitted());
        assertEquals("ACTIVE_EHR_SHARING_DIRECTIVE", permitted.getBasis());
    }
}
