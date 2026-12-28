package com.hospital.backend.service.interop;

import com.hospital.backend.enums.Role;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.model.User;
import com.hospital.backend.model.interop.PatientExternalIdentifier;
import com.hospital.backend.repository.PatientRepository;
import com.hospital.backend.repository.interop.PatientExternalIdentifierRepository;
import com.hospital.backend.security.AuthorizationService;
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
class PatientIdentifierServiceTest {

    @Mock private PatientExternalIdentifierRepository identifierRepository;
    @Mock private PatientRepository patientRepository;
    @Mock private AuthorizationService authz;

    @InjectMocks
    private PatientIdentifierService service;

    @Test
    void registerIdentifier_blocksCrossPatientCollision() {
        when(patientRepository.existsById("pat-2")).thenReturn(true);
        when(identifierRepository.findByIdentifierSystemAndIdentifierValue("urn:nic", "991234567V"))
                .thenReturn(Optional.of(PatientExternalIdentifier.builder().patientId("pat-1").build()));

        assertThrows(BadRequestException.class, () -> service.registerIdentifier(
                "pat-2", "urn:nic", "991234567V", "NIC", "SriLanka-DRP", "ORG-1"));
    }

    @Test
    void registerIdentifier_savesWithProvenance() {
        when(patientRepository.existsById("pat-1")).thenReturn(true);
        when(identifierRepository.findByIdentifierSystemAndIdentifierValue("urn:mrn:ext", "MRN-55")).thenReturn(Optional.empty());
        when(authz.getCurrentUser()).thenReturn(User.builder().id("doc-1").role(Role.DOCTOR).build());
        when(identifierRepository.save(any(PatientExternalIdentifier.class))).thenAnswer(inv -> inv.getArgument(0));

        PatientExternalIdentifier saved = service.registerIdentifier(
                "pat-1", "urn:mrn:ext", "MRN-55", "MRN", "Partner Hospital", "ORG-1");
        assertEquals("pat-1", saved.getPatientId());
        assertEquals("Partner Hospital", saved.getAssigningAuthority());
    }
}
