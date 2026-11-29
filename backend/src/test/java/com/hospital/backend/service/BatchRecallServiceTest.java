package com.hospital.backend.service;

import com.hospital.backend.dto.procurement.BatchRecallResponseDTO;
import com.hospital.backend.dto.procurement.DisposalRecordResponseDTO;
import com.hospital.backend.dto.procurement.DisposeStockRequest;
import com.hospital.backend.dto.procurement.InitiateRecallRequest;
import com.hospital.backend.enums.*;
import com.hospital.backend.model.*;
import com.hospital.backend.repository.*;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.impl.BatchRecallServiceImpl;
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
class BatchRecallServiceTest {

    @Mock
    private BatchRecallRepository recallRepository;
    @Mock
    private DisposalRecordRepository disposalRepository;
    @Mock
    private PharmacyMedicineRepository medicineRepository;
    @Mock
    private PharmacyStockBatchRepository stockBatchRepository;
    @Mock
    private PharmacyStockMovementRepository stockMovementRepository;
    @Mock
    private AuthorizationService authz;
    @Mock
    private ClinicalAuditService auditService;

    @InjectMocks
    private BatchRecallServiceImpl recallService;

    private User adminUser;
    private PharmacyMedicine amoxicillin;
    private PharmacyStockBatch batchA;

    @BeforeEach
    void setUp() {
        adminUser = User.builder()
                .id("admin-1")
                .fullName("Admin User")
                .role(Role.ADMIN)
                .build();

        amoxicillin = PharmacyMedicine.builder()
                .id("med-1")
                .medicineCode("MED-AMOX-500")
                .genericName("Amoxicillin")
                .active(true)
                .build();

        batchA = PharmacyStockBatch.builder()
                .id("batch-1")
                .medicineId("med-1")
                .batchNumber("LOT-2026-X1")
                .quantityAvailable(500.0)
                .quantityReceived(500.0)
                .status(BatchStatus.AVAILABLE)
                .unitCost(new BigDecimal("12.50"))
                .build();
    }

    @Test
    @DisplayName("Initiate Recall: Sets batch to RECALLED, zeroes available quantity, and logs quarantine movement")
    void testInitiateRecall_Success() {
        when(authz.canApproveProcurement()).thenReturn(true);
        when(authz.getCurrentUser()).thenReturn(adminUser);
        when(medicineRepository.findById("med-1")).thenReturn(Optional.of(amoxicillin));
        when(stockBatchRepository.findByMedicineIdAndStatus("med-1", BatchStatus.AVAILABLE)).thenReturn(List.of(batchA));
        when(recallRepository.count()).thenReturn(0L);
        when(recallRepository.save(any(BatchRecall.class))).thenAnswer(i -> {
            BatchRecall r = i.getArgument(0);
            r.setId("rec-saved-1");
            return r;
        });

        InitiateRecallRequest req = InitiateRecallRequest.builder()
                .medicineId("med-1")
                .batchNumber("LOT-2026-X1")
                .reason("Regulatory quality failure advisory")
                .recallLevel(RecallLevel.HOSPITAL_LEVEL)
                .build();

        BatchRecallResponseDTO res = recallService.initiateRecall(req);

        assertNotNull(res);
        assertEquals(RecallStatus.ACTIVE, res.getStatus());
        assertEquals(500.0, res.getQuarantinedQuantity());

        // Batch availability must be zeroed and marked RECALLED (blocking dispensing)
        assertEquals(0.0, batchA.getQuantityAvailable());
        assertEquals(BatchStatus.RECALLED, batchA.getStatus());
        verify(stockBatchRepository).save(batchA);

        // Stock movement must be saved
        verify(stockMovementRepository).save(argThat(m ->
                m.getMovementType() == StockMovementType.STOCK_QUARANTINED &&
                m.getQuantity() == 500.0));
    }

    @Test
    @DisplayName("Dispose Stock: Creates immutable disposal record and records STOCK_WRITTEN_OFF")
    void testDisposeStock_Success() {
        when(authz.canApproveProcurement()).thenReturn(true);
        when(authz.getCurrentUser()).thenReturn(adminUser);
        when(stockBatchRepository.findById("batch-1")).thenReturn(Optional.of(batchA));
        when(medicineRepository.findById("med-1")).thenReturn(Optional.of(amoxicillin));
        when(disposalRepository.count()).thenReturn(0L);
        when(disposalRepository.save(any(DisposalRecord.class))).thenAnswer(i -> {
            DisposalRecord d = i.getArgument(0);
            d.setId("disp-1");
            return d;
        });

        DisposeStockRequest req = DisposeStockRequest.builder()
                .batchId("batch-1")
                .quantity(500.0)
                .reason("Expired and damaged packaging")
                .disposalMethod("INCINERATION")
                .witnessName("Officer Bandara")
                .certificateReference("CERT-DISP-001")
                .build();

        DisposalRecordResponseDTO res = recallService.disposeStock(req);

        assertNotNull(res);
        assertEquals(500.0, res.getDisposedQuantity());
        assertEquals(new BigDecimal("6250.00"), res.getTotalDisposedCost());

        verify(stockMovementRepository).save(argThat(m ->
                m.getMovementType() == StockMovementType.STOCK_WRITTEN_OFF &&
                m.getQuantity() == 500.0));
    }
}
