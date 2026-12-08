package com.hospital.backend.service.ehr;

import com.hospital.backend.model.ehr.EhrProvenanceRecord;
import com.hospital.backend.repository.ehr.EhrProvenanceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EhrProvenanceServiceTest {
    @Mock
    private EhrProvenanceRepository repository;

    @InjectMocks
    private EhrProvenanceService service;

    @Test
    void recordsImmutableProvenance() {
        when(repository.save(any())).thenAnswer(i -> i.getArgument(0));
        EhrProvenanceRecord rec = service.record("DOC-1", "DOC-AUTH", "SIGN");
        assertTrue(rec.isImmutable());
    }
}
