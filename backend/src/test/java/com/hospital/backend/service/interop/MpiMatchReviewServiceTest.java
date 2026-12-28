package com.hospital.backend.service.interop;

import com.hospital.backend.enums.Role;
import com.hospital.backend.enums.interop.MpiMatchStatus;
import com.hospital.backend.model.User;
import com.hospital.backend.model.interop.MpiMatchCandidate;
import com.hospital.backend.repository.interop.MpiMatchCandidateRepository;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.ClinicalAuditService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MpiMatchReviewServiceTest {

    @Mock private MpiMatchCandidateRepository candidateRepository;
    @Mock private AuthorizationService authz;
    @Mock private ClinicalAuditService auditService;
    @InjectMocks private MpiMatchReviewService service;

    @Test
    void reviewCandidate_deniesUnauthorizedRole() {
        when(authz.getCurrentUser()).thenReturn(User.builder().id("pat-1").role(Role.PATIENT).build());
        assertThrows(AccessDeniedException.class, () -> service.reviewCandidate("c-1", true, "Verified"));
    }

    @Test
    void reviewCandidate_recordsDecisionAndReviewer() {
        when(authz.getCurrentUser()).thenReturn(User.builder().id("admin-1").role(Role.ADMIN).build());
        when(candidateRepository.findById("c-1")).thenReturn(Optional.of(
                MpiMatchCandidate.builder().id("c-1").candidatePatientId("pat-1").status(MpiMatchStatus.CANDIDATE).build()));
        when(candidateRepository.save(any(MpiMatchCandidate.class))).thenAnswer(inv -> inv.getArgument(0));

        MpiMatchCandidate reviewed = service.reviewCandidate("c-1", true, "Verified NIC and phone");
        assertEquals(MpiMatchStatus.CONFIRMED_MATCH, reviewed.getStatus());
        assertEquals("admin-1", reviewed.getReviewedByUserId());
    }
}
