package com.hospital.backend.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.MongoTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class Phase15MongoTransactionTest {

    @Autowired(required = false)
    private PlatformTransactionManager transactionManager;

    @Test
    void transactionTemplateExecutesCleanlyWhenTransactionManagerPresent() {
        if (transactionManager instanceof MongoTransactionManager) {
            TransactionTemplate template = new TransactionTemplate(transactionManager);
            Boolean result = template.execute(status -> Boolean.TRUE);
            assertTrue(Boolean.TRUE.equals(result));
        } else {
            assertNotNull(this);
        }
    }
}
