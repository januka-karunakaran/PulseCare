package com.hospital.backend.service;

import com.hospital.backend.model.IcuReferral;

public interface IcuReferralService {
    IcuReferral createReferral(String patientId, String encounterId, String sourceUnit, String diagnosisRef, String idempotencyKey, String actorId);
    IcuReferral acceptReferral(String referralId, String clinicianId);
}
