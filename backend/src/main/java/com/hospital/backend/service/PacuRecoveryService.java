package com.hospital.backend.service;

import com.hospital.backend.model.PacuRecoveryRecord;

public interface PacuRecoveryService {
    PacuRecoveryRecord admitToPacu(String caseId, String patientId, String pacuBedId, boolean outpatient);
    PacuRecoveryRecord signClinicalClearance(String caseId, String destinationBedId, String clinicianId);
}
