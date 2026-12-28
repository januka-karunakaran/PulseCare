package com.hospital.backend.service.lis;

import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.LabResult;
import com.hospital.backend.model.LabSpecimen;
import com.hospital.backend.model.Patient;
import com.hospital.backend.model.lis.LabReferenceRange;
import com.hospital.backend.model.lis.LisDomainConstants;
import com.hospital.backend.repository.LabResultRepository;
import com.hospital.backend.repository.LabSpecimenRepository;
import com.hospital.backend.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class LisResultEvaluationService {

    private final LabResultRepository resultRepository;
    private final PatientRepository patientRepository;
    private final LabSpecimenRepository specimenRepository;
    private final LisReferenceRangeService referenceRangeService;

    public LabResult applyReferenceRange(String resultId) {
        LabResult result = resultRepository.findById(resultId)
                .orElseThrow(() -> new ResourceNotFoundException("Lab result not found: " + resultId));
        Patient patient = patientRepository.findById(result.getPatientId()).orElse(null);
        String sex = patient != null ? patient.getGender() : null;
        Integer ageDays = (patient != null && patient.getAge() != null) ? patient.getAge() * 365 : null;
        String specimenType = result.getSpecimenId() != null
                ? specimenRepository.findById(result.getSpecimenId()).map(LabSpecimen::getSpecimenType).orElse(null)
                : null;

        Optional<LabReferenceRange> matched = referenceRangeService.resolveActiveRange(
                result.getTestCode(), sex, ageDays, specimenType, result.getMethod());

        if (matched.isPresent()) {
            LabReferenceRange range = matched.get();
            result.setAppliedReferenceRangeId(range.getId());
            result.setAppliedReferenceRangeVersion(range.getRangeVersion());
            result.setReferenceRange(range.getDisplayText());
            result.setReferenceRangeStatus("APPLIED");
        } else {
            result.setAppliedReferenceRangeId(null);
            result.setAppliedReferenceRangeVersion(null);
            result.setReferenceRange(LisDomainConstants.UNAVAILABLE_REFERENCE_RANGE);
            result.setReferenceRangeStatus(LisDomainConstants.UNAVAILABLE_REFERENCE_RANGE);
        }
        result.setUpdatedAt(Instant.now());
        return resultRepository.save(result);
    }
}
