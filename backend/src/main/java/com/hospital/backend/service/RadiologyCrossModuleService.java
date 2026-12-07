package com.hospital.backend.service;

import com.hospital.backend.model.RadiologyOrder;

public interface RadiologyCrossModuleService {
    RadiologyOrder orderFromClinicalUnit(String sourceUnit, String patientId, String encounterId,
                                         String siteId, String examCode, String modalityType,
                                         String indication, String idempotencyKey, String clinicianId);
}
