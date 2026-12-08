package com.hospital.backend.service.ehr;

import com.hospital.backend.model.ehr.EhrProvenanceRecord;
import com.hospital.backend.repository.ehr.EhrProvenanceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EhrProvenanceService {
    private final EhrProvenanceRepository repository;

    public EhrProvenanceRecord record(String targetResourceId, String authorId, String operation) {
        EhrProvenanceRecord rec = new EhrProvenanceRecord();
        rec.setTargetResourceId(targetResourceId);
        rec.setAuthorId(authorId);
        rec.setOperation(operation);
        rec.setImmutable(true);
        return repository.save(rec);
    }
}
