package com.hospital.backend.service;

import com.hospital.backend.model.IcuRespiratoryRecord;

public interface IcuRespiratoryService {
    IcuRespiratoryRecord recordSupport(String encounterId, String supportMode, String recordedSettings, String actorId);
}
