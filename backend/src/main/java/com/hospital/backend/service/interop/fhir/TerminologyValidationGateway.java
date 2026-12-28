package com.hospital.backend.service.interop.fhir;

import com.hospital.backend.dto.interop.TerminologyValidationResultDto;

public interface TerminologyValidationGateway {
    TerminologyValidationResultDto getStatus();
    TerminologyValidationResultDto validateCoding(String system, String code);
}
