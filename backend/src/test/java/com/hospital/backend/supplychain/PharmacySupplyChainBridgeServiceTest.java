package com.hospital.backend.supplychain;

import com.hospital.backend.enums.BatchStatus;
import com.hospital.backend.model.PharmacyMedicine;
import com.hospital.backend.model.PharmacyStockBatch;
import com.hospital.backend.model.supplychain.SupplyChainItem;
import com.hospital.backend.repository.PharmacyMedicineRepository;
import com.hospital.backend.repository.PharmacyStockBatchRepository;
import com.hospital.backend.repository.PharmacyStockMovementRepository;
import com.hospital.backend.service.supplychain.PharmacySupplyChainBridgeService;
import com.hospital.backend.service.supplychain.SupplyChainCatalogueService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PharmacySupplyChainBridgeServiceTest {

    @Mock
    private SupplyChainCatalogueService catalogueService;
    @Mock
    private PharmacyMedicineRepository pharmacyMedicineRepository;
    @Mock
    private PharmacyStockBatchRepository pharmacyBatchRepository;
    @Mock
    private PharmacyStockMovementRepository pharmacyMovementRepository;

    @InjectMocks
    private PharmacySupplyChainBridgeService bridgeService;

    @Test
    void readsAuthoritativePharmacyFefoStockWithoutDuplicateLedger() {
        SupplyChainItem item = SupplyChainItem.builder()
                .id("sc-med-1").facilityId("FAC-1").linkedPharmacyMedicineId("med-1").build();
        PharmacyMedicine med = PharmacyMedicine.builder()
                .id("med-1").medicineCode("AMOX-500").genericName("Amoxicillin").build();
        PharmacyStockBatch b1 = PharmacyStockBatch.builder()
                .id("pb-1").medicineId("med-1").quantityAvailable(120.0)
                .expiryDate(Instant.now().plus(90, ChronoUnit.DAYS)).status(BatchStatus.AVAILABLE).build();

        when(catalogueService.getById("FAC-1", "sc-med-1")).thenReturn(item);
        when(pharmacyMedicineRepository.findById("med-1")).thenReturn(Optional.of(med));
        when(pharmacyBatchRepository.findByMedicineIdAndStatusAndExpiryDateAfterOrderByExpiryDateAsc(
                eq("med-1"), eq(BatchStatus.AVAILABLE), any())).thenReturn(List.of(b1));

        var summary = bridgeService.getAuthoritativePharmacyStock("FAC-1", "sc-med-1");
        assertEquals(120.0, summary.getActiveUsableQuantity());
        assertEquals("AMOX-500", summary.getMedicineCode());
    }
}
