package com.hospital.backend.service;

import com.hospital.backend.model.EdMedicationOrder;

public interface EdMedicationOrderService {
    EdMedicationOrder createOrder(String visitId, String patientId, String medicationCode, String doseInstruction,
                                  boolean allergyReviewed, String idempotencyKey, String clinicianId);
}
