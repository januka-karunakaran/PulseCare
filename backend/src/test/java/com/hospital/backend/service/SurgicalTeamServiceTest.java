package com.hospital.backend.service;

import com.hospital.backend.dto.or.AssignSurgicalTeamRequest;
import com.hospital.backend.enums.CredentialVerificationStatus;
import com.hospital.backend.enums.SurgicalTeamRole;
import com.hospital.backend.model.SurgicalTeamAssignment;
import com.hospital.backend.repository.SurgicalTeamAssignmentRepository;
import com.hospital.backend.service.impl.SurgicalTeamServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SurgicalTeamServiceTest {

    @Mock
    private SurgicalTeamAssignmentRepository assignmentRepository;

    @InjectMocks
    private SurgicalTeamServiceImpl surgicalTeamService;

    @Test
    void assignMember_rejectsOverlappingStaffAssignment() {
        AssignSurgicalTeamRequest req = new AssignSurgicalTeamRequest();
        req.setCaseId("c1");
        req.setStaffId("doc1");
        req.setRole(SurgicalTeamRole.PRIMARY_SURGEON);
        req.setStartAt(Instant.parse("2026-12-10T08:00:00Z"));
        req.setEndAt(Instant.parse("2026-12-10T10:00:00Z"));

        when(assignmentRepository.findByStaffIdAndActiveTrueAndStartAtLessThanAndEndAtGreaterThan(any(), any(), any()))
                .thenReturn(List.of(SurgicalTeamAssignment.builder().id("a1").build()));

        assertThrows(IllegalStateException.class, () -> surgicalTeamService.assignMember(req, "admin"));
    }

    @Test
    void verifyCredential_blocksSelfVerification() {
        SurgicalTeamAssignment a = SurgicalTeamAssignment.builder()
                .id("a1").staffId("doc1").credentialStatus(CredentialVerificationStatus.NOT_VERIFIED).build();
        when(assignmentRepository.findById("a1")).thenReturn(Optional.of(a));

        assertThrows(IllegalStateException.class, () -> surgicalTeamService.verifyCredential("a1", "doc1"));
    }
}
