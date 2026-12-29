package com.hospital.backend.service.supplychain;

import com.hospital.backend.model.supplychain.SupplierCatalogPrice;
import com.hospital.backend.repository.supplychain.SupplierCatalogPriceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SupplierCatalogPriceService {

    private final SupplierCatalogPriceRepository catalogPriceRepository;

    /**
     * Appends a new effective-dated price entry and closes any prior active quote
     * without overwriting historical procurement pricing records.
     */
    public SupplierCatalogPrice publishQuotedPrice(String facilityId, SupplierCatalogPrice req) {
        String tenant = normalizeFacility(facilityId);
        if (req.getSupplierId() == null || req.getItemId() == null || req.getQuotedUnitPriceLkr() == null) {
            throw new IllegalArgumentException("Supplier, item, and quoted unit price are required");
        }
        if (req.getQuotedUnitPriceLkr().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Quoted unit price must be strictly positive");
        }
        LocalDate effectiveFrom = req.getEffectiveFrom() != null ? req.getEffectiveFrom() : LocalDate.now();
        if (req.getEffectiveTo() != null && req.getEffectiveTo().isBefore(effectiveFrom)) {
            throw new IllegalArgumentException("effectiveTo cannot precede effectiveFrom");
        }

        List<SupplierCatalogPrice> history = catalogPriceRepository
                .findByFacilityIdAndSupplierIdAndItemIdOrderByEffectiveFromDesc(tenant, req.getSupplierId(), req.getItemId());
        for (SupplierCatalogPrice prior : history) {
            if (prior.isActive()) {
                prior.setActive(false);
                if (prior.getEffectiveTo() == null || prior.getEffectiveTo().isAfter(effectiveFrom.minusDays(1))) {
                    prior.setEffectiveTo(effectiveFrom.minusDays(1));
                }
                catalogPriceRepository.save(prior);
            }
        }

        return catalogPriceRepository.save(SupplierCatalogPrice.builder()
                .facilityId(tenant)
                .supplierId(req.getSupplierId())
                .itemId(req.getItemId())
                .sku(req.getSku())
                .supplierProductCode(req.getSupplierProductCode())
                .quotedUnitPriceLkr(req.getQuotedUnitPriceLkr())
                .currency(req.getCurrency() != null ? req.getCurrency() : "LKR")
                .effectiveFrom(effectiveFrom)
                .effectiveTo(req.getEffectiveTo())
                .minimumOrderQuantity(req.getMinimumOrderQuantity() != null && req.getMinimumOrderQuantity() > 0
                        ? req.getMinimumOrderQuantity() : 1)
                .leadTimeDays(req.getLeadTimeDays())
                .active(true)
                .createdAt(Instant.now())
                .build());
    }

    public List<SupplierCatalogPrice> getPriceHistory(String facilityId, String supplierId, String itemId) {
        return catalogPriceRepository.findByFacilityIdAndSupplierIdAndItemIdOrderByEffectiveFromDesc(
                normalizeFacility(facilityId), supplierId, itemId);
    }

    public List<SupplierCatalogPrice> listActiveQuotesForItem(String facilityId, String itemId) {
        return catalogPriceRepository.findByFacilityIdAndItemIdAndActiveTrueOrderByQuotedUnitPriceLkrAsc(
                normalizeFacility(facilityId), itemId);
    }

    private String normalizeFacility(String facilityId) {
        return (facilityId == null || facilityId.isBlank()) ? "DEFAULT" : facilityId.trim();
    }
}
