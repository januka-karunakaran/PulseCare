package com.hospital.backend.service;

import com.hospital.backend.model.SurgicalSpecimenCustody;

public interface SurgicalSpecimenService {
    SurgicalSpecimenCustody collectSpecimen(String caseId, String patientId, String containerLabelId, String specimenType, String actorId);
    SurgicalSpecimenCustody acknowledgeLabReceipt(String containerLabelId, String labStaffId);
}
