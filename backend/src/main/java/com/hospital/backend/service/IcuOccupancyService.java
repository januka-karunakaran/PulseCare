package com.hospital.backend.service;

import com.hospital.backend.model.IcuBedAllocation;

public interface IcuOccupancyService {
    IcuBedAllocation allocateBed(String bedId, String patientId, String encounterId, String idempotencyKey, String actorId);
    IcuBedAllocation releaseBed(String allocationId);
}
