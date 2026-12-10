package com.hospital.backend.config;

import org.junit.jupiter.api.Test;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.mongodb.core.index.IndexOperations;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class Phase15DatabaseIndexTest {

    @Test
    void ensuresHighTrafficCompoundIndexesOnStartup() throws Exception {
        MongoTemplate template = mock(MongoTemplate.class);
        IndexOperations apptOps = mock(IndexOperations.class);
        IndexOperations auditOps = mock(IndexOperations.class);
        when(template.indexOps("appointments")).thenReturn(apptOps);
        when(template.indexOps("audit_logs")).thenReturn(auditOps);

        MongoIndexOptimizerConfig config = new MongoIndexOptimizerConfig();
        config.ensureHighTrafficIndexes(template).run(null);

        verify(apptOps, times(1)).ensureIndex(any(Index.class));
        verify(auditOps, times(1)).ensureIndex(any(Index.class));
    }
}
