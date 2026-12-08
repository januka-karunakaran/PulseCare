package com.hospital.backend.service.ehr;

import com.hospital.backend.model.ehr.EhrCarePlan;
import com.hospital.backend.repository.ehr.EhrCarePlanRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class EhrCarePlanServiceTest {
    @Mock
    private EhrCarePlanRepository repository;

    @InjectMocks
    private EhrCarePlanService service;

    @Test
    void requiresClinicianOwner() {
        EhrCarePlan p = new EhrCarePlan();
        p.setPatientId("PAT-1");
        assertThrows(IllegalArgumentException.class, () -> service.createPlan(p));
    }
}
