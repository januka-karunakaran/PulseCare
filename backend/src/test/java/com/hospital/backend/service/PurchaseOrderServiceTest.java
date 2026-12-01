package com.hospital.backend.service;

import com.hospital.backend.dto.procurement.*;
import com.hospital.backend.enums.ClinicalAuditAction;
import com.hospital.backend.enums.PurchaseOrderStatus;
import com.hospital.backend.enums.Role;
import com.hospital.backend.enums.SupplierStatus;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.model.*;
import com.hospital.backend.repository.PharmacyMedicineRepository;
import com.hospital.backend.repository.PurchaseOrderRepository;
import com.hospital.backend.repository.PurchaseRequisitionRepository;
import com.hospital.backend.repository.SupplierRepository;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.impl.PurchaseOrderServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PurchaseOrderServiceTest {

    @Mock
    private PurchaseOrderRepository poRepository;

    @Mock
    private SupplierRepository supplierRepository;

    @Mock
    private PharmacyMedicineRepository medicineRepository;

    @Mock
    private PurchaseRequisitionRepository requisitionRepository;

    @Mock
    private AuthorizationService authz;

    @Mock
    private ClinicalAuditService auditService;

    @InjectMocks
    private PurchaseOrderServiceImpl poService;

    private User pharmacistUser;
    private User adminUser;
    private Supplier approvedSupplier;
    private Supplier suspendedSupplier;
    private PharmacyMedicine amoxicillin;

    @BeforeEach
    void setUp() {
        pharmacistUser = User.builder()
                .id("pharm-1")
                .fullName("Kamal Perera")
                .email("pharmacist@pulsecare.com")
                .role(Role.PHARMACIST)
                .build();

        adminUser = User.builder()
                .id("admin-1")
                .fullName("Admin User")
                .email("admin@pulsecare.com")
                .role(Role.ADMIN)
                .build();

        approvedSupplier = Supplier.builder()
                .id("sup-1")
                .supplierCode("SUP-LANKA-01")
                .name("Lanka Pharmaceuticals Ltd")
                .status(SupplierStatus.APPROVED)
                .paymentTermsDays(30)
                .active(true)
                .build();

        suspendedSupplier = Supplier.builder()
                .id("sup-bad")
                .supplierCode("SUP-BAD-01")
                .name("Suspended Supplier")
                .status(SupplierStatus.SUSPENDED)
                .active(false)
                .build();

        amoxicillin = PharmacyMedicine.builder()
                .id("med-amox")
                .medicineCode("MED-AMOX-500")
                .genericName("Amoxicillin")
                .brandName("Amoxil")
                .dispensingUnit("CAPSULE")
                .active(true)
                .build();
    }

    @Test
    @DisplayName("Create PO: Exact BigDecimal currency and tax calculation")
    void testCreatePurchaseOrder_Success() {
        when(authz.canManageProcurement()).thenReturn(true);
        when(authz.getCurrentUser()).thenReturn(pharmacistUser);
        when(supplierRepository.findById("sup-1")).thenReturn(Optional.of(approvedSupplier));
        when(medicineRepository.findById("med-amox")).thenReturn(Optional.of(amoxicillin));
        when(poRepository.count()).thenReturn(0L);
        when(poRepository.save(any(PurchaseOrder.class))).thenAnswer(i -> {
            PurchaseOrder po = i.getArgument(0);
            po.setId("po-saved-1");
            return po;
        });

        // 1000 capsules @ 10.00 each = 10,000.00. Tax 10% = 1,000.00. Shipping = 500.00. GrandTotal = 11,500.00
        CreatePurchaseOrderRequest req = CreatePurchaseOrderRequest.builder()
                .supplierId("sup-1")
                .currency("LKR")
                .shippingCost(new BigDecimal("500.00"))
                .items(List.of(PurchaseOrderItemDTO.builder()
                        .medicineId("med-amox")
                        .orderedQuantity(1000.0)
                        .agreedUnitCost(new BigDecimal("10.00"))
                        .taxPercent(new BigDecimal("10.00"))
                        .discountPercent(BigDecimal.ZERO)
                        .build()))
                .build();

        PurchaseOrderResponseDTO res = poService.createPurchaseOrder(req);

        assertNotNull(res);
        assertEquals("SUP-LANKA-01", res.getSupplierCode());
        assertEquals(PurchaseOrderStatus.DRAFT, res.getStatus());
        assertEquals(new BigDecimal("10000.00"), res.getSubtotal());
        assertEquals(new BigDecimal("1000.00"), res.getTaxTotal());
        assertEquals(new BigDecimal("500.00"), res.getShippingCost());
        assertEquals(new BigDecimal("11500.00"), res.getGrandTotal());

        // Verify remaining quantity equals ordered quantity
        assertEquals(1000.0, res.getItems().get(0).getRemainingQuantity());
        assertEquals(0.0, res.getItems().get(0).getReceivedQuantity());

        verify(auditService).audit(isNull(), eq("PurchaseOrder"), anyString(),
                eq(ClinicalAuditAction.PURCHASE_ORDER_CREATED), eq("SUCCESS"), isNull(), anyString());
    }

    @Test
    @DisplayName("Create PO: Rejects creation for SUSPENDED supplier")
    void testCreatePurchaseOrder_SuspendedSupplier_ThrowsBadRequest() {
        when(authz.canManageProcurement()).thenReturn(true);
        when(supplierRepository.findById("sup-bad")).thenReturn(Optional.of(suspendedSupplier));

        CreatePurchaseOrderRequest req = CreatePurchaseOrderRequest.builder()
                .supplierId("sup-bad")
                .items(List.of(PurchaseOrderItemDTO.builder()
                        .medicineId("med-amox")
                        .orderedQuantity(100.0)
                        .agreedUnitCost(new BigDecimal("10.00"))
                        .build()))
                .build();

        BadRequestException ex = assertThrows(BadRequestException.class, () -> poService.createPurchaseOrder(req));
        assertTrue(ex.getMessage().contains("Cannot create or submit purchase orders for supplier in status SUSPENDED"));
    }

    @Test
    @DisplayName("Approve PO: Transitions SUBMITTED to APPROVED with approver metadata")
    void testApprovePurchaseOrder_Success() {
        PurchaseOrder po = PurchaseOrder.builder()
                .id("po-1")
                .poNumber("PO-2026-00001")
                .status(PurchaseOrderStatus.SUBMITTED)
                .supplierId("sup-1")
                .grandTotal(new BigDecimal("11500.00"))
                .build();

        when(authz.canApproveProcurement()).thenReturn(true);
        when(authz.getCurrentUser()).thenReturn(adminUser);
        when(poRepository.findById("po-1")).thenReturn(Optional.of(po));
        when(poRepository.save(any(PurchaseOrder.class))).thenAnswer(i -> i.getArgument(0));

        PurchaseOrderResponseDTO res = poService.approvePurchaseOrder("po-1");

        assertNotNull(res);
        assertEquals(PurchaseOrderStatus.APPROVED, res.getStatus());
        assertEquals("admin-1", res.getApprovedByUserId());
        assertNotNull(res.getApprovedAt());
    }

    @Test
    @DisplayName("Amend PO: Increments amendment number and updates item quantities/totals")
    void testAmendPurchaseOrder_IncrementsAmendmentNumber() {
        PurchaseOrder po = PurchaseOrder.builder()
                .id("po-1")
                .poNumber("PO-2026-00001")
                .status(PurchaseOrderStatus.APPROVED)
                .supplierId("sup-1")
                .amendmentNumber(0)
                .subtotal(new BigDecimal("10000.00"))
                .grandTotal(new BigDecimal("10000.00"))
                .build();

        when(authz.canApproveProcurement()).thenReturn(true);
        when(poRepository.findById("po-1")).thenReturn(Optional.of(po));
        when(medicineRepository.findById("med-amox")).thenReturn(Optional.of(amoxicillin));
        when(poRepository.save(any(PurchaseOrder.class))).thenAnswer(i -> i.getArgument(0));

        // Amend order to 1500 units @ 10.00 each
        AmendPurchaseOrderRequest amendReq = AmendPurchaseOrderRequest.builder()
                .amendmentReason("Increased ward consumption forecast")
                .items(List.of(PurchaseOrderItemDTO.builder()
                        .medicineId("med-amox")
                        .orderedQuantity(1500.0)
                        .agreedUnitCost(new BigDecimal("10.00"))
                        .build()))
                .build();

        PurchaseOrderResponseDTO res = poService.amendPurchaseOrder("po-1", amendReq);

        assertNotNull(res);
        assertEquals(1, res.getAmendmentNumber());
        assertEquals(new BigDecimal("15000.00"), res.getGrandTotal());
        assertEquals(1500.0, res.getItems().get(0).getRemainingQuantity());
    }

    @Test
    @DisplayName("Cancel PO: Transitions to CANCELLED with reason")
    void testCancelPurchaseOrder_Success() {
        PurchaseOrder po = PurchaseOrder.builder()
                .id("po-1")
                .poNumber("PO-2026-00001")
                .status(PurchaseOrderStatus.SUBMITTED)
                .supplierId("sup-1")
                .build();

        when(authz.canManageProcurement()).thenReturn(true);
        when(authz.getCurrentUser()).thenReturn(pharmacistUser);
        when(poRepository.findById("po-1")).thenReturn(Optional.of(po));
        when(poRepository.save(any(PurchaseOrder.class))).thenAnswer(i -> i.getArgument(0));

        PurchaseOrderResponseDTO res = poService.cancelPurchaseOrder("po-1", "Budget allocation revised");

        assertNotNull(res);
        assertEquals(PurchaseOrderStatus.CANCELLED, res.getStatus());
        assertEquals("Budget allocation revised", res.getCancellationReason());
    }
}
