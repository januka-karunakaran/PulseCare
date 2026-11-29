package com.hospital.backend.security;

import com.hospital.backend.enums.Role;
import com.hospital.backend.model.User;
import com.hospital.backend.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SupplierSecurityAuthorizationTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AuthorizationService authorizationService;

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private void mockAuth(String email, Role role) {
        User user = User.builder()
                .id("user-" + role.name().toLowerCase())
                .email(email)
                .role(role)
                .build();
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));

        Authentication auth = new UsernamePasswordAuthenticationToken(
                email, null, Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + role.name())));
        SecurityContext sc = SecurityContextHolder.createEmptyContext();
        sc.setAuthentication(auth);
        SecurityContextHolder.setContext(sc);
    }

    @Test
    @DisplayName("Admin: Has full view, manage, and approve rights for suppliers")
    void testAdmin_FullSupplierAccess() {
        mockAuth("admin@hospital.com", Role.ADMIN);

        assertTrue(authorizationService.canViewSuppliers());
        assertTrue(authorizationService.canManageSuppliers());
        assertTrue(authorizationService.canApproveSuppliers());
        assertTrue(authorizationService.canManageProcurement());
        assertTrue(authorizationService.canApproveProcurement());
    }

    @Test
    @DisplayName("Pharmacist: Can view and draft suppliers, but cannot approve")
    void testPharmacist_SupplierDraftOnly() {
        mockAuth("pharmacist@hospital.com", Role.PHARMACIST);

        assertTrue(authorizationService.canViewSuppliers());
        assertTrue(authorizationService.canManageSuppliers());
        assertFalse(authorizationService.canApproveSuppliers(), "Pharmacist must NOT have supplier approval privilege");
        assertTrue(authorizationService.canManageProcurement());
        assertFalse(authorizationService.canApproveProcurement(), "Pharmacist must NOT have procurement approval privilege");
    }

    @Test
    @DisplayName("Doctor: Denied supplier master data access")
    void testDoctor_SupplierAccessDenied() {
        mockAuth("doctor@hospital.com", Role.DOCTOR);

        assertFalse(authorizationService.canViewSuppliers());
        assertFalse(authorizationService.canManageSuppliers());
        assertFalse(authorizationService.canApproveSuppliers());
    }

    @Test
    @DisplayName("Patient: Denied supplier master data access")
    void testPatient_SupplierAccessDenied() {
        mockAuth("patient@hospital.com", Role.PATIENT);

        assertFalse(authorizationService.canViewSuppliers());
        assertFalse(authorizationService.canManageSuppliers());
        assertFalse(authorizationService.canApproveSuppliers());
    }

    @Test
    @DisplayName("Lab Tech: Denied supplier master data access")
    void testLabTech_SupplierAccessDenied() {
        mockAuth("labtech@hospital.com", Role.LAB_TECH);

        assertFalse(authorizationService.canViewSuppliers());
        assertFalse(authorizationService.canManageSuppliers());
        assertFalse(authorizationService.canApproveSuppliers());
    }

    @Test
    @DisplayName("Billing Staff: Denied supplier master data access")
    void testBillingStaff_SupplierAccessDenied() {
        mockAuth("billing@hospital.com", Role.BILLING_STAFF);

        assertFalse(authorizationService.canViewSuppliers());
        assertFalse(authorizationService.canManageSuppliers());
        assertFalse(authorizationService.canApproveSuppliers());
    }
}
