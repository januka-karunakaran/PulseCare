package com.hospital.backend.service.ehr;

import com.hospital.backend.repository.ehr.EhrRecordIndexRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class EhrRecordIndexServiceTest {
    @Mock
    private EhrRecordIndexRepository indexRepository;

    @InjectMocks
    private EhrRecordIndexService service;

    @Test
    void enforcesPatientIdorGuard() {
        assertThrows(SecurityException.class, () -> service.getScoped("PAT-1", "PAT-2", false));
    }
}
