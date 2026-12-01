package com.hospital.backend.service;

import com.hospital.backend.dto.procurement.CreateSupplierRequest;
import com.hospital.backend.dto.procurement.SupplierResponseDTO;
import com.hospital.backend.dto.procurement.UpdateSupplierRequest;
import com.hospital.backend.enums.ClinicalAuditAction;
import com.hospital.backend.enums.Role;
import com.hospital.backend.enums.SupplierStatus;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.exception.DuplicateResourceException;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.Supplier;
import com.hospital.backend.model.User;
import com.hospital.backend.repository.SupplierRepository;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.impl.SupplierServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SupplierServiceTest {

    @Mock
    private SupplierRepository supplierRepository;

    @Mock
    private AuthorizationService authz;

    @Mock
    private ClinicalAuditService auditService;

    @InjectMocks
    private SupplierServiceImpl supplierService;

    private User adminUser;
    private Supplier draftSupplier;

    @BeforeEach
    void setUp() {
        adminUser = User.builder()
                .id("admin-1")
                .email("admin@pulsecare.com")
                .role(Role.ADMIN)
                .build();

        draftSupplier = Supplier.builder()
                .id("sup-1")
                .supplierCode("SUP-MED-001")
                .name("MedPharm Lanka Ltd")
                .contactPerson("Dr. Silva")
                .email("orders@medpharm.lk")
                .phone("+94112345678")
                .address("Colombo, Sri Lanka")
                .taxNumber("VAT-123456")
                .status(SupplierStatus.DRAFT)
                .categories(List.of("PHARMACEUTICALS", "VACCINES"))
                .paymentTermsDays(30)
                .leadTimeDays(5)
                .active(true)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
    }

    @Test
    @DisplayName("Create Supplier: Successfully creates draft supplier")
    void testCreateSupplier_Success() {
        when(authz.canManageSuppliers()).thenReturn(true);
        when(supplierRepository.existsBySupplierCode("SUP-MED-001")).thenReturn(false);
        when(supplierRepository.save(any(Supplier.class))).thenAnswer(invocation -> {
            Supplier s = invocation.getArgument(0);
            s.setId("sup-new-id");
            return s;
        });

        CreateSupplierRequest req = CreateSupplierRequest.builder()
                .supplierCode("sup-med-001")
                .name("MedPharm Lanka Ltd")
                .contactPerson("Dr. Silva")
                .email("orders@medpharm.lk")
                .categories(List.of("PHARMACEUTICALS"))
                .build();

        SupplierResponseDTO res = supplierService.createSupplier(req);

        assertNotNull(res);
        assertEquals("SUP-MED-001", res.getSupplierCode());
        assertEquals("MedPharm Lanka Ltd", res.getName());
        assertEquals(SupplierStatus.DRAFT, res.getStatus());
        assertTrue(res.isActive());

        verify(auditService).audit(isNull(), eq("Supplier"), anyString(),
                eq(ClinicalAuditAction.SUPPLIER_CREATED), eq("SUCCESS"), isNull(), anyString());
    }

    @Test
    @DisplayName("Create Supplier: Rejects duplicate supplier code")
    void testCreateSupplier_DuplicateCode_ThrowsException() {
        when(authz.canManageSuppliers()).thenReturn(true);
        when(supplierRepository.existsBySupplierCode("SUP-EXISTING")).thenReturn(true);

        CreateSupplierRequest req = CreateSupplierRequest.builder()
                .supplierCode("SUP-EXISTING")
                .name("Existing Supplier")
                .build();

        assertThrows(DuplicateResourceException.class, () -> supplierService.createSupplier(req));
        verify(supplierRepository, never()).save(any());
    }

    @Test
    @DisplayName("Submit For Approval: Transitions DRAFT to PENDING_APPROVAL")
    void testSubmitForApproval_Success() {
        when(authz.canManageSuppliers()).thenReturn(true);
        when(supplierRepository.findById("sup-1")).thenReturn(Optional.of(draftSupplier));
        when(supplierRepository.save(any(Supplier.class))).thenAnswer(invocation -> invocation.getArgument(0));

        SupplierResponseDTO res = supplierService.submitForApproval("sup-1");

        assertNotNull(res);
        assertEquals(SupplierStatus.PENDING_APPROVAL, res.getStatus());
        verify(auditService).audit(isNull(), eq("Supplier"), eq("sup-1"),
                eq(ClinicalAuditAction.SUPPLIER_SUBMITTED), eq("SUCCESS"), isNull(), anyString());
    }

    @Test
    @DisplayName("Submit For Approval: Fails if not in DRAFT status")
    void testSubmitForApproval_InvalidStatus_ThrowsException() {
        draftSupplier.setStatus(SupplierStatus.APPROVED);
        when(authz.canManageSuppliers()).thenReturn(true);
        when(supplierRepository.findById("sup-1")).thenReturn(Optional.of(draftSupplier));

        assertThrows(BadRequestException.class, () -> supplierService.submitForApproval("sup-1"));
    }

    @Test
    @DisplayName("Approve Supplier: Transitions PENDING_APPROVAL to APPROVED with approver metadata")
    void testApproveSupplier_Success() {
        draftSupplier.setStatus(SupplierStatus.PENDING_APPROVAL);
        when(authz.canApproveSuppliers()).thenReturn(true);
        when(authz.getCurrentUser()).thenReturn(adminUser);
        when(supplierRepository.findById("sup-1")).thenReturn(Optional.of(draftSupplier));
        when(supplierRepository.save(any(Supplier.class))).thenAnswer(invocation -> invocation.getArgument(0));

        SupplierResponseDTO res = supplierService.approveSupplier("sup-1");

        assertNotNull(res);
        assertEquals(SupplierStatus.APPROVED, res.getStatus());
        assertEquals("admin-1", res.getApprovedByUserId());
        assertNotNull(res.getApprovedAt());
        verify(auditService).audit(isNull(), eq("Supplier"), eq("sup-1"),
                eq(ClinicalAuditAction.SUPPLIER_APPROVED), eq("SUCCESS"), isNull(), anyString());
    }

    @Test
    @DisplayName("Approve Supplier: Pharmacist or unauthorized role denied")
    void testApproveSupplier_AccessDenied() {
        when(authz.canApproveSuppliers()).thenReturn(false);

        assertThrows(AccessDeniedException.class, () -> supplierService.approveSupplier("sup-1"));
        verify(supplierRepository, never()).findById(any());
    }

    @Test
    @DisplayName("Suspend Supplier: Transitions APPROVED to SUSPENDED with reason")
    void testSuspendSupplier_Success() {
        draftSupplier.setStatus(SupplierStatus.APPROVED);
        when(authz.canApproveSuppliers()).thenReturn(true);
        when(supplierRepository.findById("sup-1")).thenReturn(Optional.of(draftSupplier));
        when(supplierRepository.save(any(Supplier.class))).thenAnswer(invocation -> invocation.getArgument(0));

        SupplierResponseDTO res = supplierService.suspendSupplier("sup-1", "Quality issue detected in recent batch");

        assertNotNull(res);
        assertEquals(SupplierStatus.SUSPENDED, res.getStatus());
        verify(auditService).audit(isNull(), eq("Supplier"), eq("sup-1"),
                eq(ClinicalAuditAction.SUPPLIER_SUSPENDED), eq("SUCCESS"), isNull(), contains("Quality issue"));
    }

    @Test
    @DisplayName("Archive Supplier: Marks supplier ARCHIVED and inactive")
    void testArchiveSupplier_Success() {
        when(authz.canApproveSuppliers()).thenReturn(true);
        when(supplierRepository.findById("sup-1")).thenReturn(Optional.of(draftSupplier));
        when(supplierRepository.save(any(Supplier.class))).thenAnswer(invocation -> invocation.getArgument(0));

        SupplierResponseDTO res = supplierService.archiveSupplier("sup-1");

        assertNotNull(res);
        assertEquals(SupplierStatus.ARCHIVED, res.getStatus());
        assertFalse(res.isActive());
        verify(auditService).audit(isNull(), eq("Supplier"), eq("sup-1"),
                eq(ClinicalAuditAction.SUPPLIER_ARCHIVED), eq("SUCCESS"), isNull(), anyString());
    }

    @Test
    @DisplayName("Update Supplier: Fails if supplier is ARCHIVED")
    void testUpdateSupplier_Archived_ThrowsException() {
        draftSupplier.setStatus(SupplierStatus.ARCHIVED);
        when(authz.canManageSuppliers()).thenReturn(true);
        when(supplierRepository.findById("sup-1")).thenReturn(Optional.of(draftSupplier));

        UpdateSupplierRequest req = UpdateSupplierRequest.builder()
                .name("New Name")
                .build();

        assertThrows(BadRequestException.class, () -> supplierService.updateSupplier("sup-1", req));
    }
}
