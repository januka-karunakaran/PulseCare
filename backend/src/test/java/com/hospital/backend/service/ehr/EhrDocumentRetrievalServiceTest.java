package com.hospital.backend.service.ehr;

import com.hospital.backend.model.ehr.EhrDocumentMetadata;
import com.hospital.backend.repository.ehr.EhrDocumentMetadataRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EhrDocumentRetrievalServiceTest {
    @Mock
    private EhrDocumentMetadataRepository metadataRepository;

    @InjectMocks
    private EhrDocumentRetrievalService service;

    @Test
    void blocksQuarantinedAndCrossPatientRetrieval() {
        EhrDocumentMetadata doc = new EhrDocumentMetadata();
        doc.setDocumentId("DOC-1");
        doc.setPatientId("PAT-1");
        doc.setStatus("QUARANTINED");
        when(metadataRepository.findByDocumentId("DOC-1")).thenReturn(Optional.of(doc));

        assertThrows(SecurityException.class, () -> service.authorizeRetrieval("DOC-1", "PAT-2", false));
        assertThrows(IllegalStateException.class, () -> service.authorizeRetrieval("DOC-1", "PAT-1", false));
    }
}
