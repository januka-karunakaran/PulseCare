package com.hospital.backend.service.impl;

import com.hospital.backend.model.RadiologyOrder;
import com.hospital.backend.repository.RadiologyOrderRepository;
import com.hospital.backend.service.RadiologyOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RadiologyOrderServiceImpl implements RadiologyOrderService {

    private final RadiologyOrderRepository repository;

    @Override
    public RadiologyOrder createOrder(String patientId, String encounterId, String siteId, String examCode,
                                      String modalityType, String clinicalIndication, String idempotencyKey, String clinicianId) {
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            var existing = repository.findByIdempotencyKey(idempotencyKey);
            if (existing.isPresent()) {
                return existing.get();
            }
        }
        return repository.save(RadiologyOrder.builder()
                .orderNumber("RAD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .idempotencyKey(idempotencyKey)
                .patientId(patientId)
                .encounterId(encounterId)
                .siteId(siteId)
                .examCode(examCode)
                .modalityType(modalityType)
                .clinicalIndication(clinicalIndication)
                .requestingClinicianId(clinicianId)
                .status("ORDERED")
                .build());
    }

    @Override
    public RadiologyOrder getOrderForActor(String orderId, String actorId, boolean isStaffOrAdmin) {
        RadiologyOrder order = repository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Radiology order not found: " + orderId));
        if (!isStaffOrAdmin && !order.getPatientId().equals(actorId)) {
            throw new AccessDeniedException("Access denied to radiology order");
        }
        return order;
    }

    @Override
    public RadiologyOrder cancelOrder(String orderId, String reason, String actorId) {
        RadiologyOrder order = repository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Radiology order not found: " + orderId));
        if ("PERFORMED".equals(order.getStatus()) || "REPORTED".equals(order.getStatus())) {
            throw new IllegalStateException("Cannot cancel order in status: " + order.getStatus());
        }
        order.setStatus("CANCELLED");
        return repository.save(order);
    }
}
