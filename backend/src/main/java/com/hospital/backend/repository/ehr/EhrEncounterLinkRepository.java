package com.hospital.backend.repository.ehr;

import com.hospital.backend.model.ehr.EhrEncounterLink;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface EhrEncounterLinkRepository extends MongoRepository<EhrEncounterLink, String> {
    Page<EhrEncounterLink> findByPatientIdOrderByOccurredAtUtcDesc(String patientId, Pageable pageable);
}
