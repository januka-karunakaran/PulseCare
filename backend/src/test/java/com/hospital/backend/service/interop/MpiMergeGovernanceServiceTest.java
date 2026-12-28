package com.hospital.backend.service.interop;

import com.hospital.backend.enums.Role;
import com.hospital.backend.model.User;
import com.hospital.backend.model.interop.PatientExternalIdentifier;
import com.hospital.backend.model.interop.PatientIdentityMergeRequest;
import com.hospital.backend.repository.PatientRepository;
import com.hospital.backend.repository.interop.PatientExternalIdentifierRepository;
import com.hospital.backend.repository.interop.PatientIdentityMergeRequestRepository;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.ClinicalAuditService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MpiMergeGovernanceServiceTest {

    @Mock private PatientIdentityMergeRequestRepository mergeRepository;
    @Mock private PatientRepository patientRepository;
    @Mock private PatientExternalIdentifierRepository identifierRepository;
    @Mock private AuthorizationService authz;
    @Mock private ClinicalAuditService auditService;

    @InjectMocks
    private MpiMergeGovernanceService service;

    @Test
    void approveMerge_deniesNonAdmin() {
        when(authz.getCurrentUser()).thenReturn(User.builder().id("doc-1").role(Role.DOCTOR).build());
        assertThrows(AccessDeniedException.class, () -> service.approveMerge("m-1"));
    }

    @Test
    void approveMerge_repointsIdentifiersToSurvivingPatient() {
        when(authz.getCurrentUser()).thenReturn(User.builder().id("admin-1").role(Role.ADMIN).build());
        PatientIdentityMergeRequest req = PatientIdentityMergeRequest.builder()
                .id("m-1").survivingPatientId("pat-1").sourcePatientId("pat-2").status("PENDING_APPROVAL").build();
        PatientExternalIdentifier srcId = PatientExternalIdentifier.builder().id("id-2").patientId("pat-2").build();
        when(mergeRepository.findById("m-1")).thenReturn(Optional.of(req));
        when(identifierRepository.findByPatientId("pat-2")).thenReturn(List.of(srcId));
        when(mergeRepository.save(any(PatientIdentityMergeRequest.class))).thenAnswer(inv -> inv.getArgument(0));

        PatientIdentityMergeRequest approved = service.approveMerge("m-1");
        assertEquals("APPROVED_MERGED", approved.getStatus());
        assertEquals("pat-1", srcId.getPatientId());
    }
}
