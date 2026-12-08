package com.hospital.backend.service.ehr;

import com.hospital.backend.model.ehr.EhrDocumentMetadata;
import com.hospital.backend.repository.ehr.EhrDocumentMetadataRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EhrDocumentRetrievalService {
    private final EhrDocumentMetadataRepository metadataRepository;

    public EhrDocumentMetadata authorizeRetrieval(String documentId, String callerPatientId, boolean isStaff) {
        EhrDocumentMetadata doc = metadataRepository.findByDocumentId(documentId)
            .orElseThrow(() -> new IllegalArgumentException("Document not found: " + documentId));
        if (!isStaff && !doc.getPatientId().equals(callerPatientId)) {
            throw new SecurityException("Cross-patient document retrieval denied");
        }
        if (!"RELEASED".equals(doc.getStatus())) {
            throw new IllegalStateException("Document not eligible for retrieval (status=" + doc.getStatus() + ")");
        }
        return doc;
    }
}
