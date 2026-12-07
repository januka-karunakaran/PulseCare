package com.hospital.backend.service.impl;

import com.hospital.backend.model.PerformedImagingExam;
import com.hospital.backend.repository.PerformedImagingExamRepository;
import com.hospital.backend.service.TechnologistWorklistService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class TechnologistWorklistServiceImpl implements TechnologistWorklistService {

    private final PerformedImagingExamRepository repository;

    @Override
    public PerformedImagingExam markPerformed(String orderId, String procedureNotes, String technologistId) {
        var existing = repository.findByOrderId(orderId);
        if (existing.isPresent()) {
            return existing.get();
        }
        return repository.save(PerformedImagingExam.builder()
                .orderId(orderId)
                .technologistId(technologistId)
                .status("PERFORMED")
                .procedureNotes(procedureNotes)
                .performedAt(Instant.now())
                .build());
    }
}
