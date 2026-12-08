package com.hospital.backend.service.ehr;

import com.hospital.backend.model.ehr.EhrPatientHistory;
import com.hospital.backend.repository.ehr.EhrPatientHistoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EhrPatientHistoryServiceTest {
    @Mock
    private EhrPatientHistoryRepository repository;

    @InjectMocks
    private EhrPatientHistoryService service;

    @Test
    void filtersRestrictedHistoryWithoutConfidentialAccess() {
        EhrPatientHistory std = new EhrPatientHistory();
        std.setSensitivityLevel("STANDARD");
        EhrPatientHistory res = new EhrPatientHistory();
        res.setSensitivityLevel("RESTRICTED");
        when(repository.findByPatientId("PAT-1")).thenReturn(List.of(std, res));

        assertEquals(1, service.getVisibleHistory("PAT-1", false).size());
        assertEquals(2, service.getVisibleHistory("PAT-1", true).size());
    }
}
