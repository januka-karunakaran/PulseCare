package com.hospital.backend.service.supplychain;

import com.hospital.backend.model.supplychain.SupplyChainCategory;
import com.hospital.backend.model.supplychain.UnitConversionRule;
import com.hospital.backend.model.supplychain.UnitOfMeasure;
import com.hospital.backend.repository.supplychain.SupplyChainCategoryRepository;
import com.hospital.backend.repository.supplychain.UnitConversionRuleRepository;
import com.hospital.backend.repository.supplychain.UnitOfMeasureRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class CategoryAndUnitService {

    private final SupplyChainCategoryRepository categoryRepository;
    private final UnitOfMeasureRepository unitRepository;
    private final UnitConversionRuleRepository conversionRepository;

    public SupplyChainCategory createCategory(String facilityId, SupplyChainCategory req) {
        String tenant = normalizeFacility(facilityId);
        if (req.getCode() == null || req.getCode().isBlank() || req.getName() == null || req.getName().isBlank()) {
            throw new IllegalArgumentException("Category code and name are required");
        }
        String code = req.getCode().trim().toUpperCase(Locale.ROOT);
        if (categoryRepository.findByFacilityIdAndCode(tenant, code).isPresent()) {
            throw new IllegalStateException("Duplicate category code: " + code);
        }
        if (req.getParentCategoryId() != null && !req.getParentCategoryId().isBlank()) {
            SupplyChainCategory parent = categoryRepository.findById(req.getParentCategoryId())
                    .orElseThrow(() -> new IllegalArgumentException("Parent category not found"));
            if (!tenant.equals(parent.getFacilityId())) {
                throw new IllegalStateException("Cross-facility parent category is forbidden");
            }
        }
        Instant now = Instant.now();
        return categoryRepository.save(SupplyChainCategory.builder()
                .facilityId(tenant)
                .code(code)
                .name(req.getName().trim())
                .parentCategoryId(req.getParentCategoryId())
                .description(req.getDescription())
                .active(true)
                .createdAt(now)
                .updatedAt(now)
                .build());
    }

    public List<SupplyChainCategory> listCategories(String facilityId, String parentCategoryId) {
        String tenant = normalizeFacility(facilityId);
        if (parentCategoryId != null && !parentCategoryId.isBlank()) {
            return categoryRepository.findByFacilityIdAndParentCategoryIdOrderByNameAsc(tenant, parentCategoryId);
        }
        return categoryRepository.findByFacilityIdOrderByNameAsc(tenant);
    }

    public UnitOfMeasure createUnit(String facilityId, UnitOfMeasure req) {
        String tenant = normalizeFacility(facilityId);
        if (req.getCode() == null || req.getCode().isBlank() || req.getName() == null || req.getName().isBlank()) {
            throw new IllegalArgumentException("Unit code and name are required");
        }
        String code = req.getCode().trim().toUpperCase(Locale.ROOT);
        if (unitRepository.findByFacilityIdAndCode(tenant, code).isPresent()) {
            throw new IllegalStateException("Duplicate unit code: " + code);
        }
        return unitRepository.save(UnitOfMeasure.builder()
                .facilityId(tenant)
                .code(code)
                .name(req.getName().trim())
                .symbol(req.getSymbol() != null ? req.getSymbol().trim() : code)
                .baseUnit(req.isBaseUnit())
                .active(true)
                .createdAt(Instant.now())
                .build());
    }

    public List<UnitOfMeasure> listUnits(String facilityId) {
        return unitRepository.findByFacilityIdOrderByNameAsc(normalizeFacility(facilityId));
    }

    public UnitConversionRule createConversionRule(String facilityId, UnitConversionRule req) {
        String tenant = normalizeFacility(facilityId);
        if (req.getFromUnitCode() == null || req.getToUnitCode() == null || req.getConversionFactor() == null) {
            throw new IllegalArgumentException("From unit, to unit, and conversion factor are required");
        }
        String from = req.getFromUnitCode().trim().toUpperCase(Locale.ROOT);
        String to = req.getToUnitCode().trim().toUpperCase(Locale.ROOT);
        if (from.equals(to)) {
            throw new IllegalArgumentException("Source and target unit codes must differ");
        }
        if (req.getConversionFactor().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Conversion factor must be strictly positive");
        }
        if (conversionRepository.findByFacilityIdAndFromUnitCodeAndToUnitCode(tenant, from, to).isPresent()) {
            throw new IllegalStateException("Conversion rule already exists: " + from + " -> " + to);
        }
        return conversionRepository.save(UnitConversionRule.builder()
                .facilityId(tenant)
                .fromUnitCode(from)
                .toUnitCode(to)
                .conversionFactor(req.getConversionFactor())
                .active(true)
                .createdAt(Instant.now())
                .build());
    }

    public BigDecimal convertQuantity(String facilityId, BigDecimal quantity, String fromUnitCode, String toUnitCode) {
        if (quantity == null || quantity.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Quantity must be non-negative");
        }
        String tenant = normalizeFacility(facilityId);
        String from = fromUnitCode.trim().toUpperCase(Locale.ROOT);
        String to = toUnitCode.trim().toUpperCase(Locale.ROOT);
        if (from.equals(to)) {
            return quantity;
        }
        var direct = conversionRepository.findByFacilityIdAndFromUnitCodeAndToUnitCode(tenant, from, to);
        if (direct.isPresent() && direct.get().isActive()) {
            return quantity.multiply(direct.get().getConversionFactor()).setScale(6, RoundingMode.HALF_UP);
        }
        var inverse = conversionRepository.findByFacilityIdAndFromUnitCodeAndToUnitCode(tenant, to, from);
        if (inverse.isPresent() && inverse.get().isActive()) {
            return quantity.divide(inverse.get().getConversionFactor(), 6, RoundingMode.HALF_UP);
        }
        throw new IllegalArgumentException("No unit conversion rule configured from " + from + " to " + to);
    }

    private String normalizeFacility(String facilityId) {
        return (facilityId == null || facilityId.isBlank()) ? "DEFAULT" : facilityId.trim();
    }
}
