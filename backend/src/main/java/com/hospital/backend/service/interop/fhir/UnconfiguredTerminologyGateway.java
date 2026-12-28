package com.hospital.backend.service.interop.fhir;

import com.hospital.backend.dto.interop.TerminologyValidationResultDto;
import com.hospital.backend.model.interop.InteropConstants;
import org.springframework.stereotype.Service;

/**
 * Fail-closed terminology validation gateway when no external SNOMED/LOINC/RxNorm server is configured.
 */
@Service
public class UnconfiguredTerminologyGateway implements TerminologyValidationGateway {

    @Override
    public TerminologyValidationResultDto getStatus() {
        return TerminologyValidationResultDto.builder()
                .configured(false)
                .validated(false)
                .status(InteropConstants.TERMINOLOGY_UNAVAILABLE)
                .message("No external FHIR terminology server (LOINC/SNOMED CT/RxNorm) is configured.")
                .build();
    }

    @Override
    public TerminologyValidationResultDto validateCoding(String system, String code) {
        return TerminologyValidationResultDto.builder()
                .configured(false)
                .validated(false)
                .system(system)
                .code(code)
                .status(InteropConstants.TERMINOLOGY_UNAVAILABLE)
                .message("Terminology provider unavailable; coding not externally validated.")
                .build();
    }
}
