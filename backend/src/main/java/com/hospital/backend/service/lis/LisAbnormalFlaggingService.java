package com.hospital.backend.service.lis;

import com.hospital.backend.enums.LabResultInterpretation;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.LabResult;
import com.hospital.backend.model.lis.LabReferenceRange;
import com.hospital.backend.model.lis.LisDomainConstants;
import com.hospital.backend.repository.LabResultRepository;
import com.hospital.backend.repository.lis.LabReferenceRangeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class LisAbnormalFlaggingService {

    private final LabResultRepository resultRepository;
    private final LabReferenceRangeRepository referenceRangeRepository;

    public LabResult evaluateFlags(String resultId) {
        LabResult result = resultRepository.findById(resultId)
                .orElseThrow(() -> new ResourceNotFoundException("Lab result not found: " + resultId));
        result.setClinicalDisclaimer(LisDomainConstants.CLINICAL_DISCLAIMER);

        if (result.getAppliedReferenceRangeId() == null || result.getNumericValue() == null) {
            result.setAbnormalFlag("UNASSESSED");
            result.setInterpretation(LabResultInterpretation.NOT_ASSESSED);
            result.setUpdatedAt(Instant.now());
            return resultRepository.save(result);
        }

        LabReferenceRange range = referenceRangeRepository.findById(result.getAppliedReferenceRangeId()).orElse(null);
        if (range == null) {
            result.setAbnormalFlag("UNASSESSED");
            result.setInterpretation(LabResultInterpretation.NOT_ASSESSED);
            result.setUpdatedAt(Instant.now());
            return resultRepository.save(result);
        }

        double val = result.getNumericValue();
        if (range.getLowNormal() != null && val < range.getLowNormal()) {
            result.setAbnormalFlag("LOW");
            result.setInterpretation(LabResultInterpretation.ABNORMAL);
        } else if (range.getHighNormal() != null && val > range.getHighNormal()) {
            result.setAbnormalFlag("HIGH");
            result.setInterpretation(LabResultInterpretation.ABNORMAL);
        } else {
            result.setAbnormalFlag("NONE");
            result.setInterpretation(LabResultInterpretation.NORMAL);
        }
        result.setUpdatedAt(Instant.now());
        return resultRepository.save(result);
    }
}
