package com.hospital.backend.service;

import com.hospital.backend.model.EdAmbulanceHandoff;

public interface EdAmbulanceHandoffService {
    EdAmbulanceHandoff recordManualHandoff(String visitId, String sbarSummary, String sendingCrew, String receivingClinicianId);
}
