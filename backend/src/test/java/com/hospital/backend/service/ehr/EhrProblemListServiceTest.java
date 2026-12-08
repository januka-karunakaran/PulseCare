package com.hospital.backend.service.ehr;

import com.hospital.backend.model.ehr.EhrProblemListEntry;
import com.hospital.backend.repository.ehr.EhrProblemListRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class EhrProblemListServiceTest {
    @Mock
    private EhrProblemListRepository repository;

    @InjectMocks
    private EhrProblemListService service;

    @Test
    void requiresClinicianAttribution() {
        EhrProblemListEntry e = new EhrProblemListEntry();
        e.setPatientId("PAT-1");
        assertThrows(IllegalArgumentException.class, () -> service.addEntry(e));
    }
}
