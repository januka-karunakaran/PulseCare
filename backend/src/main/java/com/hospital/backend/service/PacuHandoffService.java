package com.hospital.backend.service;

import com.hospital.backend.model.PacuHandoff;

public interface PacuHandoffService {
    PacuHandoff initiateHandoff(String caseId, String patientId, String sbarSummary, String sendingClinicianId);
    PacuHandoff acknowledgeHandoff(String caseId, String receivingClinicianId);
}
