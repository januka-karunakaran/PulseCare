package com.hospital.backend.service.supplychain;

import com.hospital.backend.enums.BatchStatus;
import com.hospital.backend.model.PharmacyMedicine;
import com.hospital.backend.model.PharmacyStockBatch;
import com.hospital.backend.model.PharmacyStockMovement;
import com.hospital.backend.model.supplychain.SupplyChainItem;
import com.hospital.backend.repository.PharmacyMedicineRepository;
import com.hospital.backend.repository.PharmacyStockBatchRepository;
import com.hospital.backend.repository.PharmacyStockMovementRepository;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

/**
 * Integrates SupplyChainItem catalog entries with the authoritative Pharmacy medicine
 * and batch/movement repositories without creating duplicate medication ledgers
 * or coupling inventory availability to clinical prescribing decisions.
 */
@Service
@RequiredArgsConstructor
public class PharmacySupplyChainBridgeService {

    private final SupplyChainCatalogueService catalogueService;
    private final PharmacyMedicineRepository pharmacyMedicineRepository;
    private final PharmacyStockBatchRepository pharmacyBatchRepository;
    private final PharmacyStockMovementRepository pharmacyMovementRepository;

    @Data
    @AllArgsConstructor
    public static class PharmacyStockSummary {
        private String supplyChainItemId;
        private String medicineId;
        private String medicineCode;
        private String genericName;
        private double activeUsableQuantity;
        private int activeBatchCount;
        private List<PharmacyStockBatch> fefoBatches;
    }

    public PharmacyStockSummary getAuthoritativePharmacyStock(String facilityId, String supplyChainItemId) {
        SupplyChainItem item = catalogueService.getById(facilityId, supplyChainItemId);
        if (item.getLinkedPharmacyMedicineId() == null || item.getLinkedPharmacyMedicineId().isBlank()) {
            throw new IllegalStateException("Supply chain item is not linked to a pharmacy medicine record");
        }
        String medId = item.getLinkedPharmacyMedicineId();
        PharmacyMedicine med = pharmacyMedicineRepository.findById(medId)
                .orElseThrow(() -> new IllegalArgumentException("Linked pharmacy medicine not found: " + medId));

        List<PharmacyStockBatch> fefoBatches = pharmacyBatchRepository
                .findByMedicineIdAndStatusAndExpiryDateAfterOrderByExpiryDateAsc(
                        medId, BatchStatus.AVAILABLE, Instant.now());

        double totalQty = fefoBatches.stream()
                .mapToDouble(b -> b.getQuantityAvailable() != null ? b.getQuantityAvailable() : 0.0)
                .sum();

        return new PharmacyStockSummary(
                item.getId(),
                med.getId(),
                med.getMedicineCode(),
                med.getGenericName(),
                totalQty,
                fefoBatches.size(),
                fefoBatches);
    }

    public List<PharmacyStockMovement> getPharmacyMovementHistory(String facilityId, String supplyChainItemId) {
        SupplyChainItem item = catalogueService.getById(facilityId, supplyChainItemId);
        if (item.getLinkedPharmacyMedicineId() == null || item.getLinkedPharmacyMedicineId().isBlank()) {
            return List.of();
        }
        return pharmacyMovementRepository.findByMedicineIdOrderByOccurredAtDesc(item.getLinkedPharmacyMedicineId());
    }
}
