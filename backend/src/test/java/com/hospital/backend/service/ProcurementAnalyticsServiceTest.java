package com.hospital.backend.service;

import com.hospital.backend.dto.procurement.BatchValuationDTO;
import com.hospital.backend.dto.procurement.InventoryValuationSummaryDTO;
import com.hospital.backend.dto.procurement.SupplierPerformanceMetricsDTO;
import com.hospital.backend.enums.BatchStatus;
import com.hospital.backend.enums.PurchaseOrderStatus;
import com.hospital.backend.enums.SupplierStatus;
import com.hospital.backend.model.PharmacyStockBatch;
import com.hospital.backend.model.PurchaseOrder;
import com.hospital.backend.model.Supplier;
import com.hospital.backend.repository.BatchRecallRepository;
import com.hospital.backend.repository.PharmacyStockBatchRepository;
import com.hospital.backend.repository.PurchaseOrderRepository;
import com.hospital.backend.repository.SupplierRepository;
import com.hospital.backend.repository.SupplierReturnRepository;
import com.hospital.backend.service.impl.ProcurementAnalyticsServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProcurementAnalyticsServiceTest {

    @Mock
    private PharmacyStockBatchRepository stockBatchRepository;

    @Mock
    private PurchaseOrderRepository purchaseOrderRepository;

    @Mock
    private SupplierRepository supplierRepository;

    @Mock
    private SupplierReturnRepository returnRepository;

    @Mock
    private BatchRecallRepository recallRepository;

    @InjectMocks
    private ProcurementAnalyticsServiceImpl analyticsService;

    private PharmacyStockBatch batch1;
    private PharmacyStockBatch batch2;
    private Supplier supplier1;
    private PurchaseOrder po1;

    @BeforeEach
    void setUp() {
        batch1 = PharmacyStockBatch.builder()
                .id("batch-1")
                .batchNumber("BN-001")
                .medicineId("MED-1")
                .quantityAvailable(100.0)
                .unitCost(new BigDecimal("15.50"))
                .expiryDate(Instant.now().plus(30, ChronoUnit.DAYS))
                .status(BatchStatus.AVAILABLE)
                .build();

        batch2 = PharmacyStockBatch.builder()
                .id("batch-2")
                .batchNumber("=cmd|' /C calc'!A0") // Test CSV formula injection
                .medicineId("MED-2")
                .quantityAvailable(50.0)
                .unitCost(new BigDecimal("20.00"))
                .expiryDate(Instant.now().plus(200, ChronoUnit.DAYS))
                .status(BatchStatus.AVAILABLE)
                .build();

        supplier1 = Supplier.builder()
                .id("sup-1")
                .name("Apex Pharma")
                .supplierCode("SUP-APEX")
                .status(SupplierStatus.APPROVED)
                .build();

        po1 = PurchaseOrder.builder()
                .id("po-1")
                .poNumber("PO-202611-001")
                .supplierId("sup-1")
                .status(PurchaseOrderStatus.RECEIVED)
                .grandTotal(new BigDecimal("5000.00"))
                .build();
    }

    @Test
    @DisplayName("Should correctly calculate inventory valuation summary with lot-specific costing and near-expiry")
    void testGetInventoryValuationSummary() {
        when(stockBatchRepository.findByStatus(BatchStatus.AVAILABLE)).thenReturn(Arrays.asList(batch1, batch2));

        InventoryValuationSummaryDTO summary = analyticsService.getInventoryValuationSummary();

        // 100 * 15.50 = 1550.00, 50 * 20.00 = 1000.00 => Total = 2550.00
        assertThat(summary.getTotalValuation()).isEqualByComparingTo("2550.00");
        assertThat(summary.getTotalActiveBatches()).isEqualTo(2);
        // batch1 is expiring in 30 days (< 90 days), batch2 is 200 days
        assertThat(summary.getNearExpiryBatchesCount()).isEqualTo(1);
        assertThat(summary.getNearExpiryValuation()).isEqualByComparingTo("1550.00");
        assertThat(summary.getTopValuedBatches()).hasSize(2);
        assertThat(summary.getTopValuedBatches().get(0).getBatchNumber()).isEqualTo("BN-001");
    }

    @Test
    @DisplayName("Should correctly calculate supplier performance metrics")
    void testGetSupplierPerformanceMetrics() {
        when(supplierRepository.findAll()).thenReturn(Collections.singletonList(supplier1));
        when(purchaseOrderRepository.findAll()).thenReturn(Collections.singletonList(po1));
        when(returnRepository.countBySupplierId("sup-1")).thenReturn(1L);
        when(recallRepository.countBySupplierId("sup-1")).thenReturn(0L);

        List<SupplierPerformanceMetricsDTO> metrics = analyticsService.getSupplierPerformanceMetrics();

        assertThat(metrics).hasSize(1);
        SupplierPerformanceMetricsDTO m = metrics.get(0);
        assertThat(m.getSupplierName()).isEqualTo("Apex Pharma");
        assertThat(m.getTotalPurchaseOrders()).isEqualTo(1);
        assertThat(m.getCompletedPurchaseOrders()).isEqualTo(1);
        assertThat(m.getFulfillmentRatePercentage()).isEqualTo(100.0);
        assertThat(m.getTotalSpend()).isEqualByComparingTo("5000.00");
        assertThat(m.getReturnIncidentsCount()).isEqualTo(1L);
        assertThat(m.getRecallIncidentsCount()).isEqualTo(0L);
    }

    @Test
    @DisplayName("Should sanitize CSV export to prevent formula injection")
    void testExportValuationCsvSanitization() {
        when(stockBatchRepository.findAll()).thenReturn(Arrays.asList(batch1, batch2));

        byte[] csvBytes = analyticsService.exportValuationCsv();
        String csvContent = new String(csvBytes, StandardCharsets.UTF_8);

        // Check header
        assertThat(csvContent).contains("Batch Number,Medicine ID,Quantity Available");
        // Safe batch
        assertThat(csvContent).contains("BN-001,MED-1,100.0,15.50,1550.00");
        // Sanitized batch: leading '=' should be escaped with leading single quote '\''
        assertThat(csvContent).contains("'=cmd|' /C calc'!A0");
    }
}
