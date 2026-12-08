package com.hospital.backend.repository.ehr;

import com.hospital.backend.model.ehr.EhrBreakGlassEvent;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface EhrBreakGlassRepository extends MongoRepository<EhrBreakGlassEvent, String> {
}
