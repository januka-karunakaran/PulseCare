package com.hospital.backend.service.ehr;

import com.hospital.backend.model.ehr.EhrDocumentMetadata;
import com.hospital.backend.repository.ehr.EhrDocumentMetadataRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EhrDocumentMetadataServiceTest {
    @Mock
    private EhrDocumentMetadataRepository repository;

    @InjectMocks
    private EhrDocumentMetadataService service;

    @Test
    void forcesQuarantinedStatusOnRegister() {
        EhrDocumentMetadata d = new EhrDocumentMetadata();
        d.setStatus("RELEASED");
        when(repository.save(any())).thenAnswer(i -> i.getArgument(0));
        assertEquals("QUARANTINED", service.register(d).getStatus());
    }
}
