package com.hospital.backend.service;

import com.hospital.backend.model.ImagingProcedureCatalog;

public interface ImagingProcedureService {
    ImagingProcedureCatalog createProcedure(String examCode, String label, String modalityType, int durationMinutes, boolean contrastRequired, String billingCode);
}
