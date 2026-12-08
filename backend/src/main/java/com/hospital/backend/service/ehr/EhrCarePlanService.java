package com.hospital.backend.service.ehr;

import com.hospital.backend.model.ehr.EhrCarePlan;
import com.hospital.backend.repository.ehr.EhrCarePlanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EhrCarePlanService {
    private final EhrCarePlanRepository repository;

    public EhrCarePlan createPlan(EhrCarePlan plan) {
        if (plan.getOwnerClinicianId() == null || plan.getOwnerClinicianId().isBlank()) {
            throw new IllegalArgumentException("Clinician owner is required for care plan");
        }
        return repository.save(plan);
    }
}
