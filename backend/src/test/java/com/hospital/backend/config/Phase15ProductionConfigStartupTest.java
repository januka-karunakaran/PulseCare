package com.hospital.backend.config;

import com.hospital.backend.service.readiness.ProductionConfigValidator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class Phase15ProductionConfigStartupTest {

    @Autowired
    private ProductionConfigValidator productionConfigValidator;

    @Test
    void productionConfigValidatorIsWiredAndEvaluates() {
        assertNotNull(productionConfigValidator);
        productionConfigValidator.validateProductionEnvironment(
                "prod",
                "synthetic-64-char-jwt-secret-key-for-testing-purposes-only-12345",
                "mongodb://localhost:27017/pulsecare_test"
        );
    }
}
