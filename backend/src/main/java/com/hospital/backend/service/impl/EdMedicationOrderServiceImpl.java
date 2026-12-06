package com.hospital.backend.service.impl;

import com.hospital.backend.model.EdMedicationOrder;
import com.hospital.backend.repository.EdMedicationOrderRepository;
import com.hospital.backend.service.EdMedicationOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class EdMedicationOrderServiceImpl implements EdMedicationOrderService {

    private final EdMedicationOrderRepository repository;

    @Override
    public EdMedicationOrder createOrder(String visitId, String patientId, String medicationCode, String doseInstruction,
                                         boolean allergyReviewed, String idempotencyKey, String clinicianId) {
        if (!allergyReviewed) {
            throw new IllegalStateException("Allergy review must be explicitly confirmed before ordering medication");
        }
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            var existing = repository.findByIdempotencyKey(idempotencyKey);
            if (existing.isPresent()) {
                return existing.get();
            }
        }
        return repository.save(EdMedicationOrder.builder()
                .visitId(visitId)
                .patientId(patientId)
                .medicationCode(medicationCode)
                .doseInstruction(doseInstruction)
                .allergyReviewed(true)
                .idempotencyKey(idempotencyKey)
                .status("ORDERED")
                .orderedBy(clinicianId)
                .orderedAt(Instant.now())
                .build());
    }
}
