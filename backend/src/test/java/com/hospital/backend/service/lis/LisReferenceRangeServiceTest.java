package com.hospital.backend.service.lis;

import com.hospital.backend.dto.lis.CreateReferenceRangeRequest;
import com.hospital.backend.enums.Role;
import com.hospital.backend.enums.lis.LisRuleGovernanceStatus;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.model.User;
import com.hospital.backend.model.lis.LabReferenceRange;
import com.hospital.backend.repository.lis.LabReferenceRangeRepository;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.ClinicalAuditService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LisReferenceRangeServiceTest {

    @Mock
    private LabReferenceRangeRepository repository;
    @Mock
    private AuthorizationService authz;
    @Mock
    private ClinicalAuditService auditService;

    @InjectMocks
    private LisReferenceRangeService service;

    private User doctorUser;

    @BeforeEach
    void setUp() {
        doctorUser = User.builder().id("doc-1").email("doc@hospital.test").role(Role.DOCTOR).build();
    }

    @Test
    void createDraftRange_incrementsVersionAndStartsAsDraft() {
        when(authz.getCurrentUser()).thenReturn(doctorUser);
        when(repository.findByTestCodeOrderByRangeVersionDesc("HGB")).thenReturn(List.of(
                LabReferenceRange.builder().rangeVersion(1).build()
        ));
        when(repository.save(any(LabReferenceRange.class))).thenAnswer(inv -> inv.getArgument(0));

        LabReferenceRange created = service.createDraftRange(CreateReferenceRangeRequest.builder()
                .testCode("hgb")
                .sex("FEMALE")
                .ageMinDays(6570)
                .unit("g/dL")
                .lowNormal(12.0)
                .highNormal(15.5)
                .build());

        assertEquals(2, created.getRangeVersion());
        assertEquals(LisRuleGovernanceStatus.DRAFT, created.getGovernanceStatus());
        assertEquals("FEMALE", created.getSex());
    }

    @Test
    void createDraftRange_rejectsInvertedBounds() {
        assertThrows(BadRequestException.class, () -> service.createDraftRange(CreateReferenceRangeRequest.builder()
                .testCode("HGB")
                .unit("g/dL")
                .lowNormal(20.0)
                .highNormal(10.0)
                .build()));
    }

    @Test
    void resolveActiveRange_returnsEmptyWhenNoApprovedRangeExists() {
        when(repository.findByTestCodeAndGovernanceStatusOrderByRangeVersionDesc("UNKNOWN", LisRuleGovernanceStatus.ACTIVE))
                .thenReturn(List.of());
        Optional<LabReferenceRange> resolved = service.resolveActiveRange("UNKNOWN", "MALE", 10000, "Blood", null);
        assertTrue(resolved.isEmpty());
    }
}
