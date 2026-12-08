package com.hospital.backend.service.insurance;

import com.hospital.backend.model.insurance.InsuranceBenefitPlan;
import com.hospital.backend.repository.insurance.InsuranceBenefitPlanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class InsuranceBenefitPlanService {
    private final InsuranceBenefitPlanRepository planRepository;

    public InsuranceBenefitPlan savePlan(InsuranceBenefitPlan plan) {
        planRepository.findByPlanCode(plan.getPlanCode()).ifPresent(existing -> {
            if (existing.isFrozen()) {
                throw new IllegalStateException("Cannot overwrite frozen benefit plan: " + plan.getPlanCode());
            }
        });
        return planRepository.save(plan);
    }
}
