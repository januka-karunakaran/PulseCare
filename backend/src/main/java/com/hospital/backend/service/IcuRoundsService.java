package com.hospital.backend.service;

import com.hospital.backend.model.IcuRoundsNote;

public interface IcuRoundsService {
    IcuRoundsNote signRoundsNote(String encounterId, String dailyGoals, String clinicianId);
}
