package com.hospital.backend.service;

import com.hospital.backend.model.EdBayAllocation;

public interface EdBayAllocationService {
    EdBayAllocation allocateBay(String bayId, String visitId, String idempotencyKey, String actorId);
    EdBayAllocation releaseBay(String allocationId);
}
