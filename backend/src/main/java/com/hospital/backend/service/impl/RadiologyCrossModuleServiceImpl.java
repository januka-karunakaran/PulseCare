package com.hospital.backend.service.impl;

import com.hospital.backend.model.RadiologyOrder;
import com.hospital.backend.service.RadiologyCrossModuleService;
import com.hospital.backend.service.RadiologyOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RadiologyCrossModuleServiceImpl implements RadiologyCrossModuleService {

    private final RadiologyOrderService orderService;

    @Override
    public RadiologyOrder orderFromClinicalUnit(String sourceUnit, String patientId, String encounterId,
                                                String siteId, String examCode, String modalityType,
                                                String indication, String idempotencyKey, String clinicianId) {
        if (encounterId == null || encounterId.isBlank()) {
            throw new IllegalArgumentException("Existing encounterId is required from " + sourceUnit);
        }
        return orderService.createOrder(patientId, encounterId, siteId, examCode, modalityType,
                "[" + sourceUnit + "] " + indication, idempotencyKey, clinicianId);
    }
}
