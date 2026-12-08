package com.hospital.backend.service.ehr;

import com.hospital.backend.model.ehr.EhrDocumentMetadata;
import com.hospital.backend.repository.ehr.EhrDocumentMetadataRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EhrDocumentRetentionService {
    private final EhrDocumentMetadataRepository metadataRepository;

    public EhrDocumentMetadata archiveDocument(String documentId) {
        EhrDocumentMetadata doc = metadataRepository.findByDocumentId(documentId)
            .orElseThrow(() -> new IllegalArgumentException("Document not found: " + documentId));
        if (doc.isLegalHold()) {
            throw new IllegalStateException("Cannot archive or dispose document under legal hold: " + documentId);
        }
        doc.setStatus("ARCHIVED");
        return metadataRepository.save(doc);
    }
}
