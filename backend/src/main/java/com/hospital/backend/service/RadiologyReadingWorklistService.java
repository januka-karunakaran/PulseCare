package com.hospital.backend.service;

import com.hospital.backend.model.RadiologyReadingAssignment;

public interface RadiologyReadingWorklistService {
    RadiologyReadingAssignment claimStudy(String studyInstanceUid, String priority, String radiologistId);
}
