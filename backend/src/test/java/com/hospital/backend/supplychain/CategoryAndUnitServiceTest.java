package com.hospital.backend.supplychain;

import com.hospital.backend.model.supplychain.UnitConversionRule;
import com.hospital.backend.repository.supplychain.SupplyChainCategoryRepository;
import com.hospital.backend.repository.supplychain.UnitConversionRuleRepository;
import com.hospital.backend.repository.supplychain.UnitOfMeasureRepository;
import com.hospital.backend.service.supplychain.CategoryAndUnitService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryAndUnitServiceTest {

    @Mock
    private SupplyChainCategoryRepository categoryRepository;
    @Mock
    private UnitOfMeasureRepository unitRepository;
    @Mock
    private UnitConversionRuleRepository conversionRepository;

    @InjectMocks
    private CategoryAndUnitService service;

    @Test
    void convertsDirectAndInverseUnitRulesDeterministically() {
        UnitConversionRule boxToPcs = UnitConversionRule.builder()
                .facilityId("FAC-1").fromUnitCode("BOX").toUnitCode("PCS")
                .conversionFactor(new BigDecimal("100")).active(true).build();

        when(conversionRepository.findByFacilityIdAndFromUnitCodeAndToUnitCode("FAC-1", "BOX", "PCS"))
                .thenReturn(Optional.of(boxToPcs));
        when(conversionRepository.findByFacilityIdAndFromUnitCodeAndToUnitCode("FAC-1", "PCS", "BOX"))
                .thenReturn(Optional.empty());

        BigDecimal pieces = service.convertQuantity("FAC-1", new BigDecimal("3"), "BOX", "PCS");
        assertEquals(0, new BigDecimal("300").compareTo(pieces));

        BigDecimal boxes = service.convertQuantity("FAC-1", new BigDecimal("250"), "PCS", "BOX");
        assertEquals(0, new BigDecimal("2.5").compareTo(boxes));
    }

    @Test
    void rejectsNonPositiveConversionFactor() {
        UnitConversionRule bad = UnitConversionRule.builder()
                .fromUnitCode("BOX").toUnitCode("PCS").conversionFactor(BigDecimal.ZERO).build();
        assertThrows(IllegalArgumentException.class, () -> service.createConversionRule("FAC-1", bad));
    }
}
