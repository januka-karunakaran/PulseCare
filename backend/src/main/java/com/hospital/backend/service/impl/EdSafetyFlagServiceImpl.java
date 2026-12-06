package com.hospital.backend.service.impl;

import com.hospital.backend.model.EdSafetyFlag;
import com.hospital.backend.repository.EdSafetyFlagRepository;
import com.hospital.backend.service.EdSafetyFlagService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class EdSafetyFlagServiceImpl implements EdSafetyFlagService {

    private final EdSafetyFlagRepository repository;

    @Override
    public EdSafetyFlag raiseFlag(String visitId, String flagType, String policyTemplateVersion, String actorId) {
        return repository.save(EdSafetyFlag.builder()
                .visitId(visitId)
                .flagType(flagType)
                .policyTemplateVersion(policyTemplateVersion)
                .closed(false)
                .initiatedBy(actorId)
                .initiatedAt(Instant.now())
                .build());
    }

    @Override
    public EdSafetyFlag closeFlag(String flagId, String actorId) {
        EdSafetyFlag flag = repository.findById(flagId)
                .orElseThrow(() -> new IllegalArgumentException("Safety flag not found: " + flagId));
        flag.setClosed(true);
        flag.setClosedBy(actorId);
        flag.setClosedAt(Instant.now());
        return repository.save(flag);
    }
}
