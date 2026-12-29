package com.hospital.backend.controller.supplychain;

import com.hospital.backend.model.supplychain.SupplyChainCategory;
import com.hospital.backend.model.supplychain.UnitConversionRule;
import com.hospital.backend.model.supplychain.UnitOfMeasure;
import com.hospital.backend.service.supplychain.CategoryAndUnitService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/supply-chain/metadata")
@RequiredArgsConstructor
public class CategoryAndUnitController {

    private final CategoryAndUnitService categoryAndUnitService;

    @GetMapping("/categories")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'LAB_TECH', 'DOCTOR')")
    public ResponseEntity<List<SupplyChainCategory>> listCategories(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @RequestParam(required = false) String parentCategoryId) {
        return ResponseEntity.ok(categoryAndUnitService.listCategories(facilityId, parentCategoryId));
    }

    @PostMapping("/categories")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<SupplyChainCategory> createCategory(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @RequestBody SupplyChainCategory req) {
        return ResponseEntity.ok(categoryAndUnitService.createCategory(facilityId, req));
    }

    @GetMapping("/units")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'LAB_TECH', 'DOCTOR')")
    public ResponseEntity<List<UnitOfMeasure>> listUnits(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId) {
        return ResponseEntity.ok(categoryAndUnitService.listUnits(facilityId));
    }

    @PostMapping("/units")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<UnitOfMeasure> createUnit(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @RequestBody UnitOfMeasure req) {
        return ResponseEntity.ok(categoryAndUnitService.createUnit(facilityId, req));
    }

    @PostMapping("/unit-conversions")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<UnitConversionRule> createConversionRule(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @RequestBody UnitConversionRule req) {
        return ResponseEntity.ok(categoryAndUnitService.createConversionRule(facilityId, req));
    }

    @GetMapping("/unit-conversions/convert")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'LAB_TECH')")
    public ResponseEntity<Map<String, Object>> convert(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @RequestParam BigDecimal quantity,
            @RequestParam String fromUnit,
            @RequestParam String toUnit) {
        BigDecimal converted = categoryAndUnitService.convertQuantity(facilityId, quantity, fromUnit, toUnit);
        return ResponseEntity.ok(Map.of("quantity", quantity, "fromUnit", fromUnit, "toUnit", toUnit, "convertedQuantity", converted));
    }
}
