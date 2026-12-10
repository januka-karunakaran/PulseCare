package com.hospital.backend.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class Phase15RestoredDbCompatibilityTest {

    @Autowired
    private MongoTemplate mongoTemplate;

    @Test
    void applicationStartsAndQueriesMongoTemplateCleanly() {
        assertNotNull(mongoTemplate);
        assertNotNull(mongoTemplate.getCollectionNames());
    }
}
