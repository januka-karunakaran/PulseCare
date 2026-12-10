package com.hospital.backend.readiness;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.hospital.backend.service.readiness.ProductionConfigValidator;
import org.junit.jupiter.api.Test;

class ProductionConfigValidatorTest {

    @Test
    void rejectsWeakSecretsAndLocalhostMongoInProd() {
        ProductionConfigValidator validator = new ProductionConfigValidator();
        assertThrows(IllegalStateException.class,
                () -> validator.validateProductionEnvironment("prod", "short", "mongodb://db:27017/hms"));
        assertThrows(IllegalStateException.class,
                () -> validator.validateProductionEnvironment("prod", "a".repeat(32), "mongodb://localhost:27017/hms"));
        assertDoesNotThrow(
                () -> validator.validateProductionEnvironment("prod", "a".repeat(32), "mongodb://prod-mongo:27017/hms"));
    }
}
