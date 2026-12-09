package com.hospital.backend.support;

import static org.junit.jupiter.api.Assertions.assertThrows;

import com.hospital.backend.service.support.DietaryMealOrderService;
import java.util.Set;
import org.junit.jupiter.api.Test;

class DietaryMealOrderServiceTest {

    @Test
    void blocksIncompatibleMealWhenAllergenPresent() {
        DietaryMealOrderService service = new DietaryMealOrderService();
        assertThrows(IllegalStateException.class,
                () -> service.assertMealCompatible(Set.of("PEANUT"), Set.of("RICE", "PEANUT")));
    }
}
