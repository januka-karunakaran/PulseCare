package com.hospital.backend.service;

import com.hospital.backend.dto.or.AssignSurgicalTeamRequest;
import com.hospital.backend.model.SurgicalTeamAssignment;

import java.util.List;

public interface SurgicalTeamService {
    SurgicalTeamAssignment assignMember(AssignSurgicalTeamRequest request, String actorId);
    SurgicalTeamAssignment verifyCredential(String assignmentId, String verifierId);
    List<SurgicalTeamAssignment> listCaseTeam(String caseId);
}
