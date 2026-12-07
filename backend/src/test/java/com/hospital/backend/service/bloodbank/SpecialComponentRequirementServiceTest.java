package com.hospital.backend.service.bloodbank;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SpecialComponentRequirementServiceTest {
    private final SpecialComponentRequirementService service = new SpecialComponentRequirementService();

    @Test
    void blocksUnmatchedSpecialRequirementsWithoutException() {
        assertThrows(IllegalStateException.class,
            () -> service.verifyRequirements(Set.of("IRRADIATED"), Set.of(), null));
        assertDoesNotThrow(
            () -> service.verifyRequirements(Set.of("IRRADIATED"), Set.of("IRRADIATED"), null));
    }
}
