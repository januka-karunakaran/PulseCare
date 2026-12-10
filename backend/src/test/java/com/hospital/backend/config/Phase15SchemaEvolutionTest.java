package com.hospital.backend.config;

import com.hospital.backend.service.readiness.DatabaseSchemaAuditService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class Phase15SchemaEvolutionTest {

    @Autowired
    private DatabaseSchemaAuditService databaseSchemaAuditService;

    @Test
    void databaseSchemaAuditServiceRunsOnCleanDatabase() {
        assertNotNull(databaseSchemaAuditService);
        var collections = databaseSchemaAuditService.getRequiredUniqueCollections();
        assertNotNull(collections);
    }
}
