package com.hospital.backend.service;

import com.hospital.backend.model.SurgicalImplantRecord;

import java.math.BigDecimal;

public interface SurgicalImplantService {
    SurgicalImplantRecord recordImplant(String caseId, String patientId, String udiOrSerial, String lotNumber,
                                        String manufacturer, boolean recalled, BigDecimal unitCost, String actorId);
}
