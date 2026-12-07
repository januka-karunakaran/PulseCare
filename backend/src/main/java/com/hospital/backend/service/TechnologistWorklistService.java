package com.hospital.backend.service;

import com.hospital.backend.model.PerformedImagingExam;

public interface TechnologistWorklistService {
    PerformedImagingExam markPerformed(String orderId, String procedureNotes, String technologistId);
}
