package com.hospital.backend.service;

import com.hospital.backend.dto.procurement.CreateSupplierReturnRequest;
import com.hospital.backend.dto.procurement.SupplierReturnResponseDTO;
import com.hospital.backend.enums.*;
import com.hospital.backend.model.*;
import com.hospital.backend.repository.*;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.impl.SupplierReturnServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SupplierReturnServiceTest {

    @Mock
    private SupplierReturnRepository returnRepository;
    @Mock
    private SupplierRepository supplierRepository;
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
    private SupplierReturnServiceImpl returnService;

    private User adminUser;
    private Supplier supplier;
    private PharmacyMedicine medicine;
    private PharmacyStockBatch batch;

    @BeforeEach
    void setUp() {
        adminUser = User.builder()
                .id("admin-1")
                .fullName("Admin User")
                .role(Role.ADMIN)
                .build();

        supplier = Supplier.builder()
                .id("sup-1")
                .name("Lanka Pharma")
                .status(SupplierStatus.APPROVED)
                .build();

        medicine = PharmacyMedicine.builder()
                .id("med-1")
                .medicineCode("MED-AMOX-500")
                .genericName("Amoxicillin")
                .build();

        batch = PharmacyStockBatch.builder()
                .id("batch-1")
                .medicineId("med-1")
                .batchNumber("LOT-RET-01")
                .quantityAvailable(200.0)
                .quantityReceived(200.0)
                .unitCost(new BigDecimal("10.00"))
                .build();
    }

    @Test
    @DisplayName("Create Supplier Return: Successfully creates DRAFT return with calculated cost")
    void testCreateSupplierReturn_Success() {
        when(authz.canManageProcurement()).thenReturn(true);
        when(supplierRepository.findById("sup-1")).thenReturn(Optional.of(supplier));
        when(stockBatchRepository.findById("batch-1")).thenReturn(Optional.of(batch));
        when(medicineRepository.findById("med-1")).thenReturn(Optional.of(medicine));
        when(returnRepository.count()).thenReturn(0L);
        when(returnRepository.save(any(SupplierReturn.class))).thenAnswer(i -> {
            SupplierReturn r = i.getArgument(0);
            r.setId("ret-1");
            return r;
        });

        CreateSupplierReturnRequest req = CreateSupplierReturnRequest.builder()
                .supplierId("sup-1")
                .returnReason("Damaged packaging during transit")
                .items(List.of(CreateSupplierReturnRequest.SupplierReturnItemRequest.builder()
                        .batchId("batch-1")
                        .returnQuantity(50.0)
                        .reason("Damaged seal")
                        .build()))
                .build();

        SupplierReturnResponseDTO res = returnService.createSupplierReturn(req);

        assertNotNull(res);
        assertEquals(SupplierReturnStatus.DRAFT, res.getStatus());
        assertEquals(new BigDecimal("500.00"), res.getTotalAmount());
        assertEquals(1, res.getItems().size());
    }

    @Test
    @DisplayName("Dispatch Supplier Return: Reduces batch stock and logs stock movement")
    void testDispatchSupplierReturn_Success() {
        SupplierReturn ret = SupplierReturn.builder()
                .id("ret-1")
                .returnNumber("RET-2026-00001")
                .status(SupplierReturnStatus.DRAFT)
                .items(new ArrayList<>(List.of(SupplierReturnItem.builder()
                        .medicineId("med-1")
                        .batchId("batch-1")
                        .returnQuantity(50.0)
                        .unitCost(new BigDecimal("10.00"))
                        .totalAmount(new BigDecimal("500.00"))
                        .build())))
                .totalAmount(new BigDecimal("500.00"))
                .build();

        when(authz.canApproveProcurement()).thenReturn(true);
        when(returnRepository.findById("ret-1")).thenReturn(Optional.of(ret));
        when(stockBatchRepository.findById("batch-1")).thenReturn(Optional.of(batch));
        when(returnRepository.save(any(SupplierReturn.class))).thenAnswer(i -> i.getArgument(0));

        SupplierReturnResponseDTO res = returnService.dispatchSupplierReturn("ret-1");

        assertNotNull(res);
        assertEquals(SupplierReturnStatus.DISPATCHED, res.getStatus());

        // Batch availability reduced from 200 to 150
        assertEquals(150.0, batch.getQuantityAvailable());
        verify(stockBatchRepository).save(batch);

        // Movement recorded
        verify(stockMovementRepository).save(argThat(m ->
                m.getMovementType() == StockMovementType.STOCK_WRITTEN_OFF &&
                m.getQuantity() == 50.0));
    }
}
