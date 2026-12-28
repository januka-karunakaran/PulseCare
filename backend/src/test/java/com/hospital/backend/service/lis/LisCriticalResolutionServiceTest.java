package com.hospital.backend.service.lis;

import com.hospital.backend.enums.Role;
import com.hospital.backend.enums.lis.LisCriticalAlertStatus;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.model.User;
import com.hospital.backend.model.lis.CriticalResultAlert;
import com.hospital.backend.repository.lis.CriticalResultAlertRepository;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.ClinicalAuditService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LisCriticalResolutionServiceTest {

    @Mock
    private CriticalResultAlertRepository alertRepository;
    @Mock
    private AuthorizationService authz;
    @Mock
    private ClinicalAuditService auditService;

    @InjectMocks
    private LisCriticalResolutionService service;

    @Test
    void escalateAndAcknowledge_tracksTransitionsAndRequiresAckBeforeResolve() {
        CriticalResultAlert alert = CriticalResultAlert.builder()
                .id("alert-1").patientId("pat-1").status(LisCriticalAlertStatus.OPEN).escalationLevel(0).build();
        when(alertRepository.findById("alert-1")).thenReturn(Optional.of(alert));
        when(alertRepository.save(any(CriticalResultAlert.class))).thenAnswer(inv -> inv.getArgument(0));

        CriticalResultAlert escalated = service.escalateAlert("alert-1", "chief-1", "No ack within SLA");
        assertEquals(LisCriticalAlertStatus.ESCALATED, escalated.getStatus());
        assertEquals(1, escalated.getEscalationLevel());

        assertThrows(BadRequestException.class, () -> service.resolveAlert("alert-1"));

        when(authz.getCurrentUser()).thenReturn(User.builder().id("doc-1").role(Role.DOCTOR).build());
        CriticalResultAlert acked = service.acknowledgeAlert("alert-1", "Clinician notified by phone");
        assertEquals(LisCriticalAlertStatus.ACKNOWLEDGED, acked.getStatus());

        CriticalResultAlert resolved = service.resolveAlert("alert-1");
        assertEquals(LisCriticalAlertStatus.RESOLVED, resolved.getStatus());
    }
}
