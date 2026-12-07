package com.hospital.backend.service;

import com.hospital.backend.dto.icu.IcuFlowsheetWindowDTO;

public interface IcuFlowsheetService {
    IcuFlowsheetWindowDTO getWindow(String encounterId);
}
