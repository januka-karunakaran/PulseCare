package com.hospital.backend.service;

import com.hospital.backend.model.EdSafetyFlag;

public interface EdSafetyFlagService {
    EdSafetyFlag raiseFlag(String visitId, String flagType, String policyTemplateVersion, String actorId);
    EdSafetyFlag closeFlag(String flagId, String actorId);
}
