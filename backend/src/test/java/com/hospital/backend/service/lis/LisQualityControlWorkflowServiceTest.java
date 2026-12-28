package com.hospital.backend.service.lis;

import com.hospital.backend.enums.Role;
import com.hospital.backend.enums.lis.LisQcStatus;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.model.LabTestDefinition;
import com.hospital.backend.model.User;
import com.hospital.backend.model.lis.LabQualityControlRecord;
import com.hospital.backend.repository.LabTestDefinitionRepository;
import com.hospital.backend.repository.lis.LabQualityControlRecordRepository;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.ClinicalAuditService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LisQualityControlWorkflowServiceTest {

    @Mock
    private LabQualityControlRecordRepository qcRepository;
    @Mock
    private LabTestDefinitionRepository testDefinitionRepository;
    @Mock
    private AuthorizationService authz;
    @Mock
    private ClinicalAuditService auditService;

    @InjectMocks
    private LisQualityControlWorkflowService service;

    @BeforeEach
    void setUp() {
        lenient().when(authz.getCurrentUser()).thenReturn(User.builder().id("tech-1").role(Role.LAB_TECH).build());
    }

    @Test
    void assertReleaseAllowedForTest_blocksWhenQcRequiredAndFailedOrMissing() {
        when(testDefinitionRepository.findByTestCode("GLU")).thenReturn(Optional.of(
                LabTestDefinition.builder().testCode("GLU").requiresQc(true).build()));
        when(qcRepository.findFirstByTestCodeOrderByPerformedAtDesc("GLU")).thenReturn(Optional.of(
                LabQualityControlRecord.builder().testCode("GLU").qcStatus(LisQcStatus.FAILED).build()));

        assertFalse(service.isReleaseAllowedForTest("GLU"));
        assertThrows(BadRequestException.class, () -> service.assertReleaseAllowedForTest("GLU"));
    }

    @Test
    void assertReleaseAllowedForTest_allowsWhenQcPassedAndNotExpired() {
        when(testDefinitionRepository.findByTestCode("GLU")).thenReturn(Optional.of(
                LabTestDefinition.builder().testCode("GLU").requiresQc(true).build()));
        when(qcRepository.findFirstByTestCodeOrderByPerformedAtDesc("GLU")).thenReturn(Optional.of(
                LabQualityControlRecord.builder().testCode("GLU").qcStatus(LisQcStatus.PASSED)
                        .expiresAt(Instant.now().plus(4, ChronoUnit.HOURS)).build()));

        assertTrue(service.isReleaseAllowedForTest("GLU"));
        assertDoesNotThrow(() -> service.assertReleaseAllowedForTest("GLU"));
    }
}
