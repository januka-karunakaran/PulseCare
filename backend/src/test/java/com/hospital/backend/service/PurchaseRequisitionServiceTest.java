package com.hospital.backend.service;

import com.hospital.backend.dto.procurement.ApproveRequisitionRequest;
import com.hospital.backend.dto.procurement.CreateRequisitionRequest;
import com.hospital.backend.dto.procurement.RejectRequisitionRequest;
import com.hospital.backend.dto.procurement.ReorderRecommendationDTO;
import com.hospital.backend.dto.procurement.RequisitionItemDTO;
import com.hospital.backend.dto.procurement.RequisitionResponseDTO;
import com.hospital.backend.enums.BatchStatus;
import com.hospital.backend.enums.ClinicalAuditAction;
import com.hospital.backend.enums.Role;
import com.hospital.backend.enums.RequisitionPriority;
import com.hospital.backend.enums.RequisitionStatus;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.PharmacyMedicine;
import com.hospital.backend.model.PharmacyStockBatch;
import com.hospital.backend.model.PurchaseRequisition;
import com.hospital.backend.model.RequisitionItem;
import com.hospital.backend.model.User;
import com.hospital.backend.repository.PharmacyMedicineRepository;
import com.hospital.backend.repository.PharmacyStockBatchRepository;
import com.hospital.backend.repository.PurchaseRequisitionRepository;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.impl.PurchaseRequisitionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PurchaseRequisitionServiceTest {

    @Mock
    private PurchaseRequisitionRepository requisitionRepository;

    @Mock
    private PharmacyMedicineRepository medicineRepository;

    @Mock
    private PharmacyStockBatchRepository stockBatchRepository;

    @Mock
    private AuthorizationService authz;

    @Mock
    private ClinicalAuditService auditService;

    @InjectMocks
    private PurchaseRequisitionServiceImpl requisitionService;

    private User pharmacistUser;
    private User adminUser;
    private PharmacyMedicine paracetamol;
    private PurchaseRequisition draftReq;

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
                .fullName("Admin System")
                .email("admin@pulsecare.com")
                .role(Role.ADMIN)
                .build();

        paracetamol = PharmacyMedicine.builder()
                .id("med-1")
                .medicineCode("MED-PARA-500")
                .genericName("Paracetamol")
                .brandName("Panadol")
                .dispensingUnit("TABLET")
                .active(true)
                .reorderLevel(100.0)
                .build();

        draftReq = PurchaseRequisition.builder()
                .id("req-1")
                .requisitionNumber("REQ-2026-00001")
                .requestedByUserId("pharm-1")
                .requestedByUserName("Kamal Perera")
                .department("CENTRAL_PHARMACY")
                .status(RequisitionStatus.DRAFT)
                .priority(RequisitionPriority.ROUTINE)
                .items(List.of(RequisitionItem.builder()
                        .medicineId("med-1")
                        .medicineCode("MED-PARA-500")
                        .medicineName("Paracetamol (Panadol)")
                        .unit("TABLET")
                        .requestedQuantity(500.0)
                        .approvedQuantity(500.0)
                        .estimatedUnitCost(new BigDecimal("5.50"))
                        .totalEstimatedCost(new BigDecimal("2750.00"))
                        .build()))
                .totalEstimatedCost(new BigDecimal("2750.00"))
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
    }

    @Test
    @DisplayName("Create Requisition: Successfully creates DRAFT requisition with estimated cost")
    void testCreateRequisition_Success() {
        when(authz.canManageProcurement()).thenReturn(true);
        when(authz.getCurrentUser()).thenReturn(pharmacistUser);
        when(medicineRepository.findById("med-1")).thenReturn(Optional.of(paracetamol));
        when(requisitionRepository.count()).thenReturn(0L);
        when(requisitionRepository.save(any(PurchaseRequisition.class))).thenAnswer(invocation -> {
            PurchaseRequisition pr = invocation.getArgument(0);
            pr.setId("req-saved-1");
            return pr;
        });

        CreateRequisitionRequest req = CreateRequisitionRequest.builder()
                .department("INPATIENT_PHARMACY")
                .priority(RequisitionPriority.URGENT)
                .items(List.of(RequisitionItemDTO.builder()
                        .medicineId("med-1")
                        .requestedQuantity(200.0)
                        .estimatedUnitCost(new BigDecimal("5.50"))
                        .build()))
                .justification("Low stock in central ward")
                .build();

        RequisitionResponseDTO res = requisitionService.createRequisition(req);

        assertNotNull(res);
        assertEquals(RequisitionStatus.DRAFT, res.getStatus());
        assertEquals(RequisitionPriority.URGENT, res.getPriority());
        assertEquals(1, res.getItems().size());
        assertEquals(new BigDecimal("1100.00"), res.getTotalEstimatedCost());
        verify(auditService).audit(isNull(), eq("PurchaseRequisition"), anyString(),
                eq(ClinicalAuditAction.PURCHASE_REQUISITION_CREATED), eq("SUCCESS"), isNull(), anyString());
    }

    @Test
    @DisplayName("Submit Requisition: Transitions DRAFT to SUBMITTED")
    void testSubmitRequisition_Success() {
        when(authz.canManageProcurement()).thenReturn(true);
        when(requisitionRepository.findById("req-1")).thenReturn(Optional.of(draftReq));
        when(requisitionRepository.save(any(PurchaseRequisition.class))).thenAnswer(invocation -> invocation.getArgument(0));

        RequisitionResponseDTO res = requisitionService.submitRequisition("req-1");

        assertNotNull(res);
        assertEquals(RequisitionStatus.SUBMITTED, res.getStatus());
    }

    @Test
    @DisplayName("Approve Requisition: Transitions SUBMITTED to APPROVED by independent Admin")
    void testApproveRequisition_Success() {
        draftReq.setStatus(RequisitionStatus.SUBMITTED);
        when(authz.canApproveProcurement()).thenReturn(true);
        when(authz.getCurrentUser()).thenReturn(adminUser);
        when(requisitionRepository.findById("req-1")).thenReturn(Optional.of(draftReq));
        when(requisitionRepository.save(any(PurchaseRequisition.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ApproveRequisitionRequest approveReq = ApproveRequisitionRequest.builder()
                .approvedQuantities(Map.of("med-1", 400.0))
                .notes("Approved with reduced quantity due to budget")
                .build();

        RequisitionResponseDTO res = requisitionService.approveRequisition("req-1", approveReq);

        assertNotNull(res);
        assertEquals(RequisitionStatus.APPROVED, res.getStatus());
        assertEquals("admin-1", res.getApprovedByUserId());
        assertNotNull(res.getApprovedAt());
        assertEquals(400.0, res.getItems().get(0).getApprovedQuantity());
        verify(auditService).audit(isNull(), eq("PurchaseRequisition"), eq("req-1"),
                eq(ClinicalAuditAction.PURCHASE_REQUISITION_APPROVED), eq("SUCCESS"), isNull(), anyString());
    }

    @Test
    @DisplayName("Approve Requisition: Rejects self-approval by same user (Segregation of Duties)")
    void testApproveRequisition_SelfApproval_ThrowsBadRequest() {
        draftReq.setStatus(RequisitionStatus.SUBMITTED);
        when(authz.canApproveProcurement()).thenReturn(true);
        when(authz.getCurrentUser()).thenReturn(pharmacistUser); // Same as requestedByUserId
        when(requisitionRepository.findById("req-1")).thenReturn(Optional.of(draftReq));

        BadRequestException ex = assertThrows(BadRequestException.class,
                () -> requisitionService.approveRequisition("req-1", null));
        assertTrue(ex.getMessage().contains("Segregation of duties"));
    }

    @Test
    @DisplayName("Reject Requisition: Transitions SUBMITTED to REJECTED with mandatory reason")
    void testRejectRequisition_Success() {
        draftReq.setStatus(RequisitionStatus.SUBMITTED);
        when(authz.canApproveProcurement()).thenReturn(true);
        when(requisitionRepository.findById("req-1")).thenReturn(Optional.of(draftReq));
        when(requisitionRepository.save(any(PurchaseRequisition.class))).thenAnswer(invocation -> invocation.getArgument(0));

        RejectRequisitionRequest rejectReq = RejectRequisitionRequest.builder()
                .reason("Duplicate request, PO already open for this medicine")
                .build();

        RequisitionResponseDTO res = requisitionService.rejectRequisition("req-1", rejectReq);

        assertNotNull(res);
        assertEquals(RequisitionStatus.REJECTED, res.getStatus());
        assertEquals("Duplicate request, PO already open for this medicine", res.getRejectionReason());
        assertNotNull(res.getRejectedAt());
    }

    @Test
    @DisplayName("Reorder Recommendations: Identifies medicines with stock below reorder level")
    void testGetReorderRecommendations_Success() {
        when(authz.canManageProcurement()).thenReturn(true);
        when(medicineRepository.findAll()).thenReturn(List.of(paracetamol));
        // Available stock is 30, reorder level is 100 -> should recommend reorder
        PharmacyStockBatch batch = PharmacyStockBatch.builder()
                .medicineId("med-1")
                .quantityAvailable(30.0)
                .status(BatchStatus.AVAILABLE)
                .build();
        when(stockBatchRepository.findByMedicineIdAndStatus("med-1", BatchStatus.AVAILABLE))
                .thenReturn(List.of(batch));

        List<ReorderRecommendationDTO> recommendations = requisitionService.getReorderRecommendations();

        assertNotNull(recommendations);
        assertEquals(1, recommendations.size());
        ReorderRecommendationDTO rec = recommendations.get(0);
        assertEquals("med-1", rec.getMedicineId());
        assertEquals(30.0, rec.getCurrentStock());
        assertEquals(100.0, rec.getReorderLevel());
        assertEquals(170.0, rec.getSuggestedOrderQuantity()); // (100 * 2) - 30 = 170
        assertEquals("HIGH", rec.getUrgency());
    }
}
