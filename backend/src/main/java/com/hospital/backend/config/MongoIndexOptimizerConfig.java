package com.hospital.backend.config;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;

@Configuration
public class MongoIndexOptimizerConfig {

    @Bean
    public ApplicationRunner ensureHighTrafficIndexes(MongoTemplate mongoTemplate) {
        return args -> {
            mongoTemplate.indexOps("appointments").ensureIndex(
                    new Index().on("patientId", Sort.Direction.ASC)
                            .on("appointmentDate", Sort.Direction.DESC)
                            .named("idx_appointments_patient_date"));
            mongoTemplate.indexOps("audit_logs").ensureIndex(
                    new Index().on("actorId", Sort.Direction.ASC)
                            .on("timestamp", Sort.Direction.DESC)
                            .named("idx_audit_actor_ts"));
        };
    }
}
