package com.hospital.backend.service;

import com.hospital.backend.model.EdCriticalResultAck;

public interface EdCriticalResultAckService {
    EdCriticalResultAck acknowledge(String visitId, String resultId, String policyVersion, String escalationReason, String clinicianId);
}
