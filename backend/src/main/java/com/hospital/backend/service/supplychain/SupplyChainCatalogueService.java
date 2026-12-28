package com.hospital.backend.service.supplychain;

import com.hospital.backend.enums.supplychain.InventoryClassification;
import com.hospital.backend.enums.supplychain.InventoryItemStatus;
import com.hospital.backend.model.supplychain.SupplyChainItem;
import com.hospital.backend.repository.supplychain.SupplyChainItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class SupplyChainCatalogueService {

    private final SupplyChainItemRepository itemRepository;

    public SupplyChainItem createItem(String facilityId, SupplyChainItem request) {
        String tenant = normalizeFacility(facilityId);
        if (request.getSku() == null || request.getSku().isBlank()) {
            throw new IllegalArgumentException("SKU is required");
        }
        if (request.getName() == null || request.getName().isBlank()) {
            throw new IllegalArgumentException("Item name is required");
        }
        if (request.getClassification() == null) {
            throw new IllegalArgumentException("Item classification is required");
        }
        if (request.getBaseUnitCode() == null || request.getBaseUnitCode().isBlank()) {
            throw new IllegalArgumentException("Base unit code is required");
        }
        String normalizedSku = request.getSku().trim().toUpperCase(Locale.ROOT);
        if (itemRepository.findByFacilityIdAndSku(tenant, normalizedSku).isPresent()) {
            throw new IllegalStateException("Duplicate SKU for facility: " + normalizedSku);
        }
        Instant now = Instant.now();
        SupplyChainItem entity = SupplyChainItem.builder()
                .facilityId(tenant)
                .sku(normalizedSku)
                .name(request.getName().trim())
                .description(request.getDescription())
                .categoryId(request.getCategoryId())
                .subcategoryId(request.getSubcategoryId())
                .baseUnitCode(request.getBaseUnitCode().trim().toUpperCase(Locale.ROOT))
                .classification(request.getClassification())
                .status(request.getStatus() != null ? request.getStatus() : InventoryItemStatus.ACTIVE)
                .batchTracked(request.isBatchTracked())
                .expiryTracked(request.isExpiryTracked())
                .defaultReorderLevel(request.getDefaultReorderLevel() != null ? request.getDefaultReorderLevel() : 10)
                .standardUnitCostLkr(request.getStandardUnitCostLkr())
                .linkedPharmacyMedicineId(request.getLinkedPharmacyMedicineId())
                .attributes(request.getAttributes() != null ? request.getAttributes() : java.util.Map.of())
                .createdAt(now)
                .updatedAt(now)
                .build();
        return itemRepository.save(entity);
    }

    public SupplyChainItem updateItem(String facilityId, String id, SupplyChainItem update) {
        String tenant = normalizeFacility(facilityId);
        SupplyChainItem existing = getById(tenant, id);
        if (update.getName() != null && !update.getName().isBlank()) {
            existing.setName(update.getName().trim());
        }
        if (update.getDescription() != null) {
            existing.setDescription(update.getDescription());
        }
        if (update.getCategoryId() != null) {
            existing.setCategoryId(update.getCategoryId());
        }
        if (update.getSubcategoryId() != null) {
            existing.setSubcategoryId(update.getSubcategoryId());
        }
        if (update.getClassification() != null) {
            existing.setClassification(update.getClassification());
        }
        if (update.getStatus() != null) {
            existing.setStatus(update.getStatus());
        }
        if (update.getDefaultReorderLevel() != null) {
            existing.setDefaultReorderLevel(update.getDefaultReorderLevel());
        }
        if (update.getStandardUnitCostLkr() != null) {
            existing.setStandardUnitCostLkr(update.getStandardUnitCostLkr());
        }
        existing.setUpdatedAt(Instant.now());
        return itemRepository.save(existing);
    }

    public SupplyChainItem getById(String facilityId, String id) {
        String tenant = normalizeFacility(facilityId);
        SupplyChainItem item = itemRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Inventory item not found: " + id));
        if (!tenant.equals(item.getFacilityId())) {
            throw new IllegalStateException("Cross-facility inventory access denied");
        }
        return item;
    }

    public List<SupplyChainItem> listItems(
            String facilityId,
            InventoryClassification classification,
            InventoryItemStatus status,
            String query) {
        String tenant = normalizeFacility(facilityId);
        List<SupplyChainItem> items = classification != null
                ? itemRepository.findByFacilityIdAndClassificationOrderByNameAsc(tenant, classification)
                : itemRepository.findByFacilityIdOrderByNameAsc(tenant);
        String q = query != null ? query.trim().toLowerCase(Locale.ROOT) : "";
        return items.stream()
                .filter(i -> status == null || i.getStatus() == status)
                .filter(i -> q.isEmpty()
                        || (i.getName() != null && i.getName().toLowerCase(Locale.ROOT).contains(q))
                        || (i.getSku() != null && i.getSku().toLowerCase(Locale.ROOT).contains(q)))
                .toList();
    }

    private String normalizeFacility(String facilityId) {
        return (facilityId == null || facilityId.isBlank()) ? "DEFAULT" : facilityId.trim();
    }
}
