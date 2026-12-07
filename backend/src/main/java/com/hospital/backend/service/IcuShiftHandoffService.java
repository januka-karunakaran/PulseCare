package com.hospital.backend.service;

import com.hospital.backend.model.IcuShiftHandoff;

public interface IcuShiftHandoffService {
    IcuShiftHandoff createHandoff(String encounterId, String sbarSummary, String outgoingId);
    IcuShiftHandoff acknowledgeHandoff(String handoffId, String incomingId);
}
