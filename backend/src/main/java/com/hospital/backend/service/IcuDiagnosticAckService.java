package com.hospital.backend.service;

import com.hospital.backend.model.IcuDiagnosticAck;

public interface IcuDiagnosticAckService {
    IcuDiagnosticAck acknowledgeResult(String encounterId, String labResultId, String clinicianId);
}
