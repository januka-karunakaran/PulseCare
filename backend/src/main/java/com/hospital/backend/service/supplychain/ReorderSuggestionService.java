package com.hospital.backend.service.supplychain;

import com.hospital.backend.dto.supplychain.ReorderSuggestionDTO;
import com.hospital.backend.model.supplychain.StockBalance;
import com.hospital.backend.model.supplychain.SupplierCatalogPrice;
import com.hospital.backend.repository.supplychain.StockBalanceRepository;
import com.hospital.backend.repository.supplychain.SupplierCatalogPriceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReorderSuggestionService {

    private final StockBalanceRepository balanceRepository;
    private final SupplierCatalogPriceRepository catalogPriceRepository;

    public List<ReorderSuggestionDTO> generateSuggestions(String facilityId, String locationId) {
        String tenant = normalizeFacility(facilityId);
        List<StockBalance> balances = (locationId != null && !locationId.isBlank())
                ? balanceRepository.findByFacilityIdAndLocationId(tenant, locationId)
                : balanceRepository.findByFacilityId(tenant);

        return balances.stream()
                .filter(b -> b.getReorderLevel() != null && b.getAvailableQuantity() != null)
                .filter(b -> b.getAvailableQuantity().compareTo(b.getReorderLevel()) <= 0)
                .map(b -> buildSuggestion(tenant, b))
                .toList();
    }

    private ReorderSuggestionDTO buildSuggestion(String tenant, StockBalance b) {
        BigDecimal target = b.getReorderLevel().multiply(new BigDecimal("2"));
        BigDecimal suggested = target.subtract(b.getAvailableQuantity()).max(BigDecimal.ONE);

        List<SupplierCatalogPrice> quotes = catalogPriceRepository
                .findByFacilityIdAndItemIdAndActiveTrueOrderByQuotedUnitPriceLkrAsc(tenant, b.getItemId());
        Integer leadTime = quotes.isEmpty() ? null : quotes.get(0).getLeadTimeDays();
        String note = leadTime != null
                ? "Calculated from available <= reorderLevel; supplier lead time " + leadTime + "d (not an approved requisition)"
                : "Calculated from available <= reorderLevel; supplier lead time NOT_CONFIGURED (not an approved requisition)";

        return ReorderSuggestionDTO.builder()
                .itemId(b.getItemId())
                .sku(b.getSku())
                .locationId(b.getLocationId())
                .onHandQuantity(b.getOnHandQuantity())
                .reservedQuantity(b.getReservedQuantity())
                .availableQuantity(b.getAvailableQuantity())
                .reorderLevel(b.getReorderLevel())
                .suggestedOrderQuantity(suggested)
                .supplierLeadTimeDays(leadTime)
                .approvedPurchaseRequest(false)
                .basisNote(note)
                .build();
    }

    private String normalizeFacility(String facilityId) {
        return (facilityId == null || facilityId.isBlank()) ? "DEFAULT" : facilityId.trim();
    }
}
