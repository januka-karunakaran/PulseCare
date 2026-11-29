package com.hospital.backend.service.impl;

import com.hospital.backend.dto.procurement.BatchValuationDTO;
import com.hospital.backend.dto.procurement.InventoryValuationSummaryDTO;
import com.hospital.backend.dto.procurement.SupplierPerformanceMetricsDTO;
import com.hospital.backend.enums.BatchStatus;
import com.hospital.backend.enums.PurchaseOrderStatus;
import com.hospital.backend.model.PharmacyStockBatch;
import com.hospital.backend.model.PurchaseOrder;
import com.hospital.backend.model.Supplier;
import com.hospital.backend.repository.BatchRecallRepository;
import com.hospital.backend.repository.PharmacyStockBatchRepository;
import com.hospital.backend.repository.PurchaseOrderRepository;
import com.hospital.backend.repository.SupplierRepository;
import com.hospital.backend.repository.SupplierReturnRepository;
import com.hospital.backend.service.ProcurementAnalyticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProcurementAnalyticsServiceImpl implements ProcurementAnalyticsService {

    private final PharmacyStockBatchRepository stockBatchRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final SupplierRepository supplierRepository;
    private final SupplierReturnRepository returnRepository;
    private final BatchRecallRepository recallRepository;

    @Override
    public InventoryValuationSummaryDTO getInventoryValuationSummary() {
        List<PharmacyStockBatch> activeBatches = stockBatchRepository.findByStatus(BatchStatus.AVAILABLE);
        Instant now = Instant.now();
        Instant nearExpiryThreshold = now.plus(90, ChronoUnit.DAYS);

        BigDecimal totalValuation = BigDecimal.ZERO;
        long nearExpiryCount = 0;
        BigDecimal nearExpiryValuation = BigDecimal.ZERO;
        Map<String, BigDecimal> valuationByMedicine = new HashMap<>();
        List<BatchValuationDTO> valuationList = new ArrayList<>();

        for (PharmacyStockBatch batch : activeBatches) {
            BigDecimal unitCost = batch.getUnitCost() != null ? batch.getUnitCost() : BigDecimal.ZERO;
            Double qty = batch.getQuantityAvailable() != null ? batch.getQuantityAvailable() : 0.0;
            BigDecimal batchVal = unitCost.multiply(BigDecimal.valueOf(qty)).setScale(2, RoundingMode.HALF_UP);

            totalValuation = totalValuation.add(batchVal);

            String medKey = batch.getMedicineId() != null ? batch.getMedicineId() : "UNKNOWN";
            valuationByMedicine.put(medKey, valuationByMedicine.getOrDefault(medKey, BigDecimal.ZERO).add(batchVal));

            boolean isNearExpiry = batch.getExpiryDate() != null && batch.getExpiryDate().isBefore(nearExpiryThreshold);
            if (isNearExpiry) {
                nearExpiryCount++;
                nearExpiryValuation = nearExpiryValuation.add(batchVal);
            }

            valuationList.add(BatchValuationDTO.builder()
                    .batchId(batch.getId())
                    .batchNumber(batch.getBatchNumber())
                    .medicineId(batch.getMedicineId())
                    .quantityAvailable(qty)
                    .unitCost(unitCost)
                    .totalValuation(batchVal)
                    .expiryDate(batch.getExpiryDate())
                    .status(batch.getStatus().name())
                    .purchaseOrderId(batch.getPurchaseOrderId())
                    .grnId(batch.getGrnId())
                    .build());
        }

        valuationList.sort(Comparator.comparing(BatchValuationDTO::getTotalValuation, Comparator.nullsLast(BigDecimal::compareTo)).reversed());
        List<BatchValuationDTO> topValued = valuationList.stream().limit(10).collect(Collectors.toList());

        return InventoryValuationSummaryDTO.builder()
                .totalValuation(totalValuation.setScale(2, RoundingMode.HALF_UP))
                .totalActiveBatches(activeBatches.size())
                .nearExpiryBatchesCount(nearExpiryCount)
                .nearExpiryValuation(nearExpiryValuation.setScale(2, RoundingMode.HALF_UP))
                .topValuedBatches(topValued)
                .valuationByMedicine(valuationByMedicine)
                .build();
    }

    @Override
    public List<BatchValuationDTO> getBatchesValuation() {
        List<PharmacyStockBatch> batches = stockBatchRepository.findAll();
        List<BatchValuationDTO> result = new ArrayList<>();

        for (PharmacyStockBatch batch : batches) {
            BigDecimal unitCost = batch.getUnitCost() != null ? batch.getUnitCost() : BigDecimal.ZERO;
            Double qty = batch.getQuantityAvailable() != null ? batch.getQuantityAvailable() : 0.0;
            BigDecimal totalVal = unitCost.multiply(BigDecimal.valueOf(qty)).setScale(2, RoundingMode.HALF_UP);

            result.add(BatchValuationDTO.builder()
                    .batchId(batch.getId())
                    .batchNumber(batch.getBatchNumber())
                    .medicineId(batch.getMedicineId())
                    .quantityAvailable(qty)
                    .unitCost(unitCost)
                    .totalValuation(totalVal)
                    .expiryDate(batch.getExpiryDate())
                    .status(batch.getStatus() != null ? batch.getStatus().name() : "UNKNOWN")
                    .purchaseOrderId(batch.getPurchaseOrderId())
                    .grnId(batch.getGrnId())
                    .build());
        }

        result.sort(Comparator.comparing(BatchValuationDTO::getTotalValuation, Comparator.nullsLast(BigDecimal::compareTo)).reversed());
        return result;
    }

    @Override
    public List<BatchValuationDTO> getNearExpiryBatches(int thresholdDays) {
        Instant threshold = Instant.now().plus(thresholdDays, ChronoUnit.DAYS);
        List<PharmacyStockBatch> batches = stockBatchRepository.findByStatus(BatchStatus.AVAILABLE);

        return batches.stream()
                .filter(b -> b.getExpiryDate() != null && b.getExpiryDate().isBefore(threshold))
                .map(batch -> {
                    BigDecimal unitCost = batch.getUnitCost() != null ? batch.getUnitCost() : BigDecimal.ZERO;
                    Double qty = batch.getQuantityAvailable() != null ? batch.getQuantityAvailable() : 0.0;
                    BigDecimal totalVal = unitCost.multiply(BigDecimal.valueOf(qty)).setScale(2, RoundingMode.HALF_UP);
                    return BatchValuationDTO.builder()
                            .batchId(batch.getId())
                            .batchNumber(batch.getBatchNumber())
                            .medicineId(batch.getMedicineId())
                            .quantityAvailable(qty)
                            .unitCost(unitCost)
                            .totalValuation(totalVal)
                            .expiryDate(batch.getExpiryDate())
                            .status(batch.getStatus().name())
                            .purchaseOrderId(batch.getPurchaseOrderId())
                            .grnId(batch.getGrnId())
                            .build();
                })
                .sorted(Comparator.comparing(BatchValuationDTO::getExpiryDate))
                .collect(Collectors.toList());
    }

    @Override
    public List<SupplierPerformanceMetricsDTO> getSupplierPerformanceMetrics() {
        List<Supplier> suppliers = supplierRepository.findAll();
        List<PurchaseOrder> allOrders = purchaseOrderRepository.findAll();

        Map<String, List<PurchaseOrder>> ordersBySupplier = allOrders.stream()
                .filter(o -> o.getSupplierId() != null)
                .collect(Collectors.groupingBy(PurchaseOrder::getSupplierId));

        List<SupplierPerformanceMetricsDTO> metrics = new ArrayList<>();

        for (Supplier s : suppliers) {
            List<PurchaseOrder> poList = ordersBySupplier.getOrDefault(s.getId(), Collections.emptyList());
            long totalPos = poList.size();
            long completedPos = poList.stream().filter(o -> o.getStatus() == PurchaseOrderStatus.RECEIVED || o.getStatus() == PurchaseOrderStatus.CLOSED).count();

            BigDecimal totalSpend = poList.stream()
                    .filter(o -> o.getStatus() != PurchaseOrderStatus.CANCELLED && o.getStatus() != PurchaseOrderStatus.REJECTED)
                    .map(o -> o.getGrandTotal() != null ? o.getGrandTotal() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .setScale(2, RoundingMode.HALF_UP);

            double fulfillmentRate = totalPos > 0 ? ((double) completedPos / (double) totalPos) * 100.0 : 0.0;

            long returnCount = returnRepository.countBySupplierId(s.getId());
            long recallCount = recallRepository.countBySupplierId(s.getId());

            metrics.add(SupplierPerformanceMetricsDTO.builder()
                    .supplierId(s.getId())
                    .supplierName(s.getName())
                    .totalPurchaseOrders(totalPos)
                    .completedPurchaseOrders(completedPos)
                    .totalSpend(totalSpend)
                    .fulfillmentRatePercentage(Math.round(fulfillmentRate * 100.0) / 100.0)
                    .returnIncidentsCount(returnCount)
                    .recallIncidentsCount(recallCount)
                    .build());
        }

        return metrics;
    }

    @Override
    public byte[] exportValuationCsv() {
        List<BatchValuationDTO> batches = getBatchesValuation();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (PrintWriter writer = new PrintWriter(baos, true, StandardCharsets.UTF_8)) {
            writer.println("Batch Number,Medicine ID,Quantity Available,Unit Cost,Total Valuation,Expiry Date,Status");
            for (BatchValuationDTO b : batches) {
                writer.println(String.format("%s,%s,%s,%s,%s,%s,%s",
                        sanitizeCsv(b.getBatchNumber()),
                        sanitizeCsv(b.getMedicineId()),
                        b.getQuantityAvailable() != null ? b.getQuantityAvailable().toString() : "0",
                        b.getUnitCost() != null ? b.getUnitCost().toPlainString() : "0.00",
                        b.getTotalValuation() != null ? b.getTotalValuation().toPlainString() : "0.00",
                        b.getExpiryDate() != null ? b.getExpiryDate().toString() : "N/A",
                        sanitizeCsv(b.getStatus())
                ));
            }
            writer.flush();
        }
        return baos.toByteArray();
    }

    private String sanitizeCsv(String val) {
        if (val == null) return "";
        String trimmed = val.trim();
        if (trimmed.startsWith("=") || trimmed.startsWith("+") || trimmed.startsWith("-") || trimmed.startsWith("@") || trimmed.startsWith("\t")) {
            return "'" + trimmed.replace("\"", "\"\"");
        }
        if (trimmed.contains(",") || trimmed.contains("\"") || trimmed.contains("\n")) {
            return "\"" + trimmed.replace("\"", "\"\"") + "\"";
        }
        return trimmed;
    }
}
