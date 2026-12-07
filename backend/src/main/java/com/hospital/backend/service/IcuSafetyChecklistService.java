package com.hospital.backend.service;

import com.hospital.backend.model.IcuSafetyChecklist;

import java.util.List;

public interface IcuSafetyChecklistService {
    IcuSafetyChecklist attestChecklist(String encounterId, String bundleName, String policyVersion, List<String> items, String actorId);
}
