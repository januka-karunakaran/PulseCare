package com.hospital.backend.service;

import com.hospital.backend.enums.EdVisitStatus;
import com.hospital.backend.model.EdVisit;

public interface EdVisitService {
    EdVisit createVisit(String siteId, String patientId, String encounterId, String arrivalSource, String idempotencyKey);
    EdVisit transitionStatus(String visitId, EdVisitStatus targetStatus);
    EdVisit getVisitForActor(String visitId, String actorId, boolean isStaffOrAdmin);
}
