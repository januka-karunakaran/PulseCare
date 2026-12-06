package com.hospital.backend.security;

import com.hospital.backend.enums.Role;
import com.hospital.backend.model.Patient;
import com.hospital.backend.model.User;
import com.hospital.backend.repository.AppointmentRepository;
import com.hospital.backend.repository.DoctorRepository;
import com.hospital.backend.repository.PatientRepository;
import com.hospital.backend.repository.PrescriptionRepository;
import com.hospital.backend.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class Phase03SecurityMatrixTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private PrescriptionRepository prescriptionRepository;

    @InjectMocks
    private AuthorizationService authorizationService;

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private void mockAuth(String id, String email, Role role) {
        User user = User.builder()
                .id(id)
                .email(email)
                .role(role)
                .build();
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                email, null, Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + role.name())));
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    @Test
    @DisplayName("PATIENT role cannot access another patient's clinical coordination records (IDOR protection)")
    void patientCannotAccessOtherPatientCoordination() {
        mockAuth("pat-1", "pat1@pulsecare.com", Role.PATIENT);
        when(patientRepository.findById("pat-1")).thenReturn(Optional.of(Patient.builder().id("pat-1").userId("pat-1").build()));
        assertTrue(authorizationService.canAccessPatient("pat-1"));
        assertFalse(authorizationService.canAccessPatient("pat-2"));
    }

    @Test
    @DisplayName("DOCTOR role is denied access when no doctor-patient relationship exists")
    void doctorWithoutRelationshipDenied() {
        mockAuth("doc-1", "doc1@pulsecare.com", Role.DOCTOR);
        when(doctorRepository.findByUserId("doc-1")).thenReturn(Optional.empty());
        assertFalse(authorizationService.canAccessPatient("pat-2"));
    }

    @Test
    @DisplayName("PHARMACIST role can manage procurement suppliers while PATIENT cannot")
    void procurementRoleMatrix() {
        mockAuth("pharm-1", "pharm@pulsecare.com", Role.PHARMACIST);
        assertTrue(authorizationService.canManageSuppliers());

        SecurityContextHolder.clearContext();
        mockAuth("pat-1", "pat1@pulsecare.com", Role.PATIENT);
        assertFalse(authorizationService.canManageSuppliers());
    }

    @Test
    @DisplayName("ADMIN role has full access across procurement and patient coordination")
    void adminFullAccessMatrix() {
        mockAuth("admin-1", "admin@pulsecare.com", Role.ADMIN);
        assertTrue(authorizationService.canManageSuppliers());
        assertTrue(authorizationService.canAccessPatient("pat-99"));
    }
}
