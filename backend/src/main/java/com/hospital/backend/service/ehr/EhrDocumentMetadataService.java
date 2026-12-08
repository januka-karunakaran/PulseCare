package com.hospital.backend.service.ehr;

import com.hospital.backend.model.ehr.EhrDocumentMetadata;
import com.hospital.backend.repository.ehr.EhrDocumentMetadataRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EhrDocumentMetadataService {
    private final EhrDocumentMetadataRepository repository;

    public EhrDocumentMetadata register(EhrDocumentMetadata doc) {
        doc.setStatus("QUARANTINED");
        return repository.save(doc);
    }
}
