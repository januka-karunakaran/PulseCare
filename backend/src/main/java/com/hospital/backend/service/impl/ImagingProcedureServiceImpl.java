package com.hospital.backend.service.impl;

import com.hospital.backend.model.ImagingProcedureCatalog;
import com.hospital.backend.repository.ImagingProcedureRepository;
import com.hospital.backend.service.ImagingProcedureService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ImagingProcedureServiceImpl implements ImagingProcedureService {

    private final ImagingProcedureRepository repository;

    @Override
    public ImagingProcedureCatalog createProcedure(String examCode, String label, String modalityType, int durationMinutes, boolean contrastRequired, String billingCode) {
        if (repository.existsByExamCode(examCode)) {
            throw new IllegalArgumentException("Exam code already exists: " + examCode);
        }
        return repository.save(ImagingProcedureCatalog.builder()
                .examCode(examCode)
                .label(label)
                .modalityType(modalityType)
                .defaultDurationMinutes(durationMinutes)
                .contrastRequiredReference(contrastRequired)
                .billingCodeReference(billingCode)
                .active(true)
                .build());
    }
}
