package com.hospital.backend.service.lis;

import com.hospital.backend.enums.LabResultWorkflowStatus;
import com.hospital.backend.enums.Role;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.model.LabResult;
import com.hospital.backend.model.User;
import com.hospital.backend.model.lis.LabResultVerificationRecord;
import com.hospital.backend.repository.LabResultRepository;
import com.hospital.backend.repository.lis.LabResultVerificationRecordRepository;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.ClinicalAuditService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LisResultVerificationServiceTest {

    @Mock
    private LabResultRepository resultRepository;
    @Mock
    private LabResultVerificationRecordRepository verificationRepository;
    @Mock
    private AuthorizationService authz;
    @Mock
    private ClinicalAuditService auditService;

    @InjectMocks
    private LisResultVerificationService service;

    @Test
    void verifyResult_rejectsUnauthorizedRole() {
        when(authz.getCurrentUser()).thenReturn(User.builder().id("pat-1").role(Role.PATIENT).build());
        assertThrows(AccessDeniedException.class, () -> service.verifyResult("res-1", "Trying to verify"));
    }

    @Test
    void verifyResult_verifiesEnteredResultAndSavesAuditRecord() {
        when(authz.getCurrentUser()).thenReturn(User.builder().id("tech-1").role(Role.LAB_TECH).build());
        when(resultRepository.findById("res-1")).thenReturn(Optional.of(
                LabResult.builder().id("res-1").patientId("pat-1").testCode("HGB")
                        .workflowStatus(LabResultWorkflowStatus.ENTERED).build()));
        when(resultRepository.save(any(LabResult.class))).thenAnswer(inv -> inv.getArgument(0));

        LabResult verified = service.verifyResult("res-1", "Technical check passed");
        assertEquals(LabResultWorkflowStatus.VERIFIED, verified.getWorkflowStatus());
        assertNotNull(verified.getVerifiedAt());
        verify(verificationRepository).save(any(LabResultVerificationRecord.class));
    }

    @Test
    void verifyResult_rejectsAlreadyReleasedResult() {
        when(authz.getCurrentUser()).thenReturn(User.builder().id("doc-1").role(Role.DOCTOR).build());
        when(resultRepository.findById("res-1")).thenReturn(Optional.of(
                LabResult.builder().id("res-1").workflowStatus(LabResultWorkflowStatus.RELEASED).build()));
        assertThrows(BadRequestException.class, () -> service.verifyResult("res-1", "Duplicate"));
    }
}
