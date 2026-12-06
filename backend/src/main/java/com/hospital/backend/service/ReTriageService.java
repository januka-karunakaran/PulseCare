package com.hospital.backend.service;

import com.hospital.backend.model.ReTriageEvent;

import java.util.List;

public interface ReTriageService {
    ReTriageEvent recordReTriage(String visitId, String previousCategory, String newCategory,
                                 String reasonForChange, String policyVersion, String clinicianId);
    List<ReTriageEvent> getHistory(String visitId);
}
