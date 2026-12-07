package com.hospital.backend.service;

import com.hospital.backend.model.RadiologyCriticalFinding;

public interface RadiologyCriticalFindingService {
    RadiologyCriticalFinding flagCritical(String reportId, String actorId);
    RadiologyCriticalFinding acknowledge(String reportId, String clinicianId);
}
