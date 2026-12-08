package com.hospital.backend.service.insurance;

import com.hospital.backend.model.insurance.InsuranceBenefitPlan;
import com.hospital.backend.repository.insurance.InsuranceBenefitPlanRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InsuranceBenefitPlanServiceTest {
    @Mock
    private InsuranceBenefitPlanRepository planRepository;

    @InjectMocks
    private InsuranceBenefitPlanService service;

    @Test
    void blocksOverwriteOfFrozenPlan() {
        InsuranceBenefitPlan frozen = new InsuranceBenefitPlan();
        frozen.setPlanCode("PLAN-1");
        frozen.setFrozen(true);
        when(planRepository.findByPlanCode("PLAN-1")).thenReturn(Optional.of(frozen));

        InsuranceBenefitPlan update = new InsuranceBenefitPlan();
        update.setPlanCode("PLAN-1");
        assertThrows(IllegalStateException.class, () -> service.savePlan(update));
    }
}
