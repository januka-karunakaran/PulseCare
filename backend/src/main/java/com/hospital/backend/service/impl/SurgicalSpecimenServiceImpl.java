package com.hospital.backend.service.impl;

import com.hospital.backend.model.SurgicalSpecimenCustody;
import com.hospital.backend.repository.SurgicalSpecimenCustodyRepository;
import com.hospital.backend.service.SurgicalSpecimenService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class SurgicalSpecimenServiceImpl implements SurgicalSpecimenService {

    private final SurgicalSpecimenCustodyRepository repository;

    @Override
    public SurgicalSpecimenCustody collectSpecimen(String caseId, String patientId, String containerLabelId, String specimenType, String actorId) {
        if (repository.findByContainerLabelId(containerLabelId).isPresent()) {
            throw new IllegalStateException("Duplicate specimen container label: " + containerLabelId);
        }
        SurgicalSpecimenCustody specimen = SurgicalSpecimenCustody.builder()
                .caseId(caseId)
                .patientId(patientId)
                .containerLabelId(containerLabelId)
                .specimenType(specimenType)
                .collectedBy(actorId)
                .collectedAt(Instant.now())
                .status("COLLECTED")
                .build();
        return repository.save(specimen);
    }

    @Override
    public SurgicalSpecimenCustody acknowledgeLabReceipt(String containerLabelId, String labStaffId) {
        SurgicalSpecimenCustody specimen = repository.findByContainerLabelId(containerLabelId)
                .orElseThrow(() -> new IllegalArgumentException("Specimen not found: " + containerLabelId));
        specimen.setReceivedByLabStaffId(labStaffId);
        specimen.setReceivedAt(Instant.now());
        specimen.setStatus("RECEIVED_BY_LAB");
        return repository.save(specimen);
    }
}
