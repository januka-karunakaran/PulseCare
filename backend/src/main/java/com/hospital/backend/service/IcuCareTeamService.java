package com.hospital.backend.service;

import com.hospital.backend.model.IcuCareTeamAssignment;

public interface IcuCareTeamService {
    IcuCareTeamAssignment assignMember(String encounterId, String staffId, String role, String actorId);
}
