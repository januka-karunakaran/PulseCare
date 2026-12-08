package com.hospital.backend.service.insurance;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CoverageCoordinationServiceTest {
    private final CoverageCoordinationService service = new CoverageCoordinationService();

    @Test
    void blocksMultiplePrimaryCoverages() {
        assertThrows(IllegalStateException.class,
            () -> service.validatePriorityOrder(List.of("PRIMARY", "PRIMARY")));
        assertDoesNotThrow(
            () -> service.validatePriorityOrder(List.of("PRIMARY", "SECONDARY")));
    }
}
