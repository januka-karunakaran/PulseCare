package com.hospital.backend.service.lis;

import com.hospital.backend.dto.lis.LisEnterResultRequest;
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

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LisResultPublicationServiceTest {

    @Mock
    private LabResultRepository resultRepository;
    @Mock
    private LabResultVerificationRecordRepository verificationRepository;
    @Mock
    private LisQualityControlWorkflowService qcWorkflowService;
    @Mock
    private AuthorizationService authz;
    @Mock
    private ClinicalAuditService auditService;

    @InjectMocks
    private LisResultPublicationService service;

    @Test
    void authorizeAndRelease_requiresVerifiedStatus() {
        when(authz.getCurrentUser()).thenReturn(User.builder().id("doc-1").role(Role.DOCTOR).build());
        when(resultRepository.findById("res-1")).thenReturn(Optional.of(
                LabResult.builder().id("res-1").workflowStatus(LabResultWorkflowStatus.ENTERED).build()));

        assertThrows(BadRequestException.class, () -> service.authorizeAndRelease("res-1", "Approve"));
    }

    @Test
    void amendPublishedResult_preservesOriginalAsCorrectedAndCreatesRevision2() {
        when(authz.getCurrentUser()).thenReturn(User.builder().id("doc-1").role(Role.DOCTOR).build());
        LabResult original = LabResult.builder()
                .id("res-1").labOrderId("ord-1").specimenId("spc-1").patientId("pat-1")
                .testCode("HGB").testName("Hemoglobin").unit("g/dL").numericValue(14.0).revision(1)
                .workflowStatus(LabResultWorkflowStatus.RELEASED).build();
        when(resultRepository.findById("res-1")).thenReturn(Optional.of(original));
        when(resultRepository.save(any(LabResult.class))).thenAnswer(inv -> {
            LabResult r = inv.getArgument(0);
            if (r.getId() == null) r.setId("res-2");
            return r;
        });

        LabResult amended = service.amendPublishedResult("res-1",
                LisEnterResultRequest.builder().specimenId("spc-1").testCode("HGB").resultType("NUMERIC").numericValue(13.8).build(),
                "Corrected transcription error");

        assertEquals(LabResultWorkflowStatus.CORRECTED, original.getWorkflowStatus());
        assertEquals(14.0, original.getNumericValue());
        assertEquals(2, amended.getRevision());
        assertEquals("res-1", amended.getCorrectedResultId());
        assertEquals(LabResultWorkflowStatus.ENTERED, amended.getWorkflowStatus());
        verify(verificationRepository).save(any(LabResultVerificationRecord.class));
    }
}
