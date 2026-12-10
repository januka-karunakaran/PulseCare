package com.hospital.backend.config;

import com.hospital.backend.service.readiness.ProductionConfigValidator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
class Phase15ProductionConfigStartupTest {

    @Autowired
    private ProductionConfigValidator productionConfigValidator;

    @Test
    void productionConfigValidatorIsWiredAndRejectsUnsafeProdDefaults() {
        assertNotNull(productionConfigValidator);
        assertThrows(IllegalStateException.class, () ->
                productionConfigValidator.validateProductionEnvironment(
                        "prod",
                        "short",
                        "mongodb://localhost:27017/pulsecare"
                ));
        assertDoesNotThrow(() ->
                productionConfigValidator.validateProductionEnvironment(
                        "dev",
                        "dev-secret",
                        "mongodb://localhost:27017/pulsecare_dev"
                ));
    }
}
