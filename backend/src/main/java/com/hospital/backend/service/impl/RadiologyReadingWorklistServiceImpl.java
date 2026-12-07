package com.hospital.backend.service.impl;

import com.hospital.backend.model.RadiologyReadingAssignment;
import com.hospital.backend.repository.RadiologyReadingAssignmentRepository;
import com.hospital.backend.service.RadiologyReadingWorklistService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class RadiologyReadingWorklistServiceImpl implements RadiologyReadingWorklistService {

    private final RadiologyReadingAssignmentRepository repository;

    @Override
    public RadiologyReadingAssignment claimStudy(String studyInstanceUid, String priority, String radiologistId) {
        var existing = repository.findByStudyInstanceUid(studyInstanceUid);
        if (existing.isPresent() && !existing.get().getAssignedRadiologistId().equals(radiologistId)) {
            throw new IllegalStateException("Study already claimed by another radiologist");
        }
        if (existing.isPresent()) {
            return existing.get();
        }
        return repository.save(RadiologyReadingAssignment.builder()
                .studyInstanceUid(studyInstanceUid)
                .assignedRadiologistId(radiologistId)
                .priority(priority)
                .status("CLAIMED")
                .assignedAt(Instant.now())
                .build());
    }
}
