package com.hospital.backend.service.lis;

import com.hospital.backend.dto.lis.CreateLisOrderRequest;
import com.hospital.backend.enums.ClinicalAuditAction;
import com.hospital.backend.enums.LabOrderStatus;
import com.hospital.backend.enums.OrderPriority;
import com.hospital.backend.enums.lis.LisDepartment;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.ClinicalEncounter;
import com.hospital.backend.model.LabOrder;
import com.hospital.backend.model.LabTestDefinition;
import com.hospital.backend.model.Patient;
import com.hospital.backend.model.User;
import com.hospital.backend.model.lis.LabOrderStatusHistory;
import com.hospital.backend.repository.ClinicalEncounterRepository;
import com.hospital.backend.repository.LabOrderRepository;
import com.hospital.backend.repository.LabTestDefinitionRepository;
import com.hospital.backend.repository.PatientRepository;
import com.hospital.backend.repository.lis.LabOrderStatusHistoryRepository;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.ClinicalAuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LisOrderService {

    private final LabOrderRepository labOrderRepository;
    private final LabTestDefinitionRepository testDefinitionRepository;
    private final PatientRepository patientRepository;
    private final ClinicalEncounterRepository encounterRepository;
    private final LabOrderStatusHistoryRepository orderHistoryRepository;
    private final AuthorizationService authz;
    private final ClinicalAuditService auditService;

    public LabOrder createOrder(CreateLisOrderRequest request) {
        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found: " + request.getPatientId()));
        if (request.getEncounterId() != null && !request.getEncounterId().isBlank()) {
            ClinicalEncounter encounter = encounterRepository.findById(request.getEncounterId())
                    .orElseThrow(() -> new ResourceNotFoundException("Clinical encounter not found: " + request.getEncounterId()));
            if (!patient.getId().equals(encounter.getPatientId())) {
                throw new BadRequestException("Encounter does not belong to patient " + patient.getId());
            }
        }
        List<LabOrder.OrderedTestItem> items = new ArrayList<>();
        LisDepartment derivedDept = request.getPrimaryDepartment();
        for (String rawCode : request.getTestCodes()) {
            String code = rawCode.trim().toUpperCase();
            LabTestDefinition def = testDefinitionRepository.findByTestCode(code)
                    .orElseThrow(() -> new ResourceNotFoundException("Laboratory test not found: " + code));
            if (!def.isActive()) {
                throw new BadRequestException("Laboratory test is inactive: " + code);
            }
            if (derivedDept == null && def.getDepartment() != null) {
                derivedDept = def.getDepartment();
            }
            items.add(LabOrder.OrderedTestItem.builder()
                    .testCode(def.getTestCode())
                    .testName(def.getTestName())
                    .category(def.getCategory())
                    .specimenType(def.getSpecimenType())
                    .defaultUnit(def.getDefaultUnit())
                    .referenceRange(def.getReferenceRangeMetadata())
                    .build());
        }
        User actor = authz.getCurrentUser();
        Instant now = Instant.now();
        LabOrder saved = labOrderRepository.save(LabOrder.builder()
                .orderNumber("LAB-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .patientId(patient.getId())
                .doctorId(actor.getId())
                .encounterId(request.getEncounterId())
                .appointmentId(request.getAppointmentId())
                .facilityId(request.getFacilityId())
                .primaryDepartment(derivedDept != null ? derivedDept : LisDepartment.GENERAL)
                .orderedTests(items)
                .priority(request.getPriority() != null ? request.getPriority() : OrderPriority.ROUTINE)
                .clinicalNotes(request.getClinicalNotes())
                .status(LabOrderStatus.ORDERED)
                .orderedAt(now)
                .orderedByUserId(actor.getId())
                .createdAt(now)
                .updatedAt(now)
                .build());
        orderHistoryRepository.save(LabOrderStatusHistory.builder()
                .labOrderId(saved.getId())
                .fromStatus(null)
                .toStatus(LabOrderStatus.ORDERED)
                .reason("Order created")
                .changedByUserId(actor.getId())
                .changedAt(now)
                .build());
        auditService.audit(patient.getId(), "LabOrder", saved.getId(),
                ClinicalAuditAction.LAB_ORDER_CREATED, "SUCCESS", null,
                "Created LIS order " + saved.getOrderNumber());
        return saved;
    }

    public LabOrder getOrder(String orderId) {
        LabOrder order = labOrderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Lab order not found: " + orderId));
        if (!authz.canAccessPatient(order.getPatientId())) {
            throw new AccessDeniedException("Access denied to patient lab order");
        }
        return order;
    }

    public List<LabOrder> getPatientOrders(String patientId) {
        if (!authz.canAccessPatient(patientId)) {
            throw new AccessDeniedException("Access denied to patient lab orders");
        }
        return labOrderRepository.findByPatientIdOrderByOrderedAtDesc(patientId);
    }
}
