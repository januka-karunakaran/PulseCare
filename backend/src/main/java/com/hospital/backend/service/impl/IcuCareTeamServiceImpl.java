package com.hospital.backend.service.impl;

import com.hospital.backend.model.IcuCareTeamAssignment;
import com.hospital.backend.repository.IcuCareTeamRepository;
import com.hospital.backend.service.IcuCareTeamService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class IcuCareTeamServiceImpl implements IcuCareTeamService {

    private final IcuCareTeamRepository repository;

    @Override
    public IcuCareTeamAssignment assignMember(String encounterId, String staffId, String role, String actorId) {
        return repository.save(IcuCareTeamAssignment.builder()
                .encounterId(encounterId)
                .staffId(staffId)
                .role(role)
                .credentialStatus("NOT_VERIFIED")
                .active(true)
                .assignedAt(Instant.now())
                .assignedBy(actorId)
                .build());
    }
}
