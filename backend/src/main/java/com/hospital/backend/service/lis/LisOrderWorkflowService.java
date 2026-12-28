package com.hospital.backend.service.lis;

import com.hospital.backend.enums.ClinicalAuditAction;
import com.hospital.backend.enums.LabOrderStatus;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.LabOrder;
import com.hospital.backend.model.User;
import com.hospital.backend.model.lis.LabOrderStatusHistory;
import com.hospital.backend.repository.LabOrderRepository;
import com.hospital.backend.repository.lis.LabOrderStatusHistoryRepository;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.ClinicalAuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class LisOrderWorkflowService {

    private static final Map<LabOrderStatus, Set<LabOrderStatus>> ALLOWED_TRANSITIONS =
            new EnumMap<>(LabOrderStatus.class);

    static {
        ALLOWED_TRANSITIONS.put(LabOrderStatus.DRAFT, EnumSet.of(LabOrderStatus.ORDERED, LabOrderStatus.CANCELLED));
        ALLOWED_TRANSITIONS.put(LabOrderStatus.ORDERED, EnumSet.of(LabOrderStatus.ACCEPTED, LabOrderStatus.COLLECTION_PENDING, LabOrderStatus.CANCELLED));
        ALLOWED_TRANSITIONS.put(LabOrderStatus.ACCEPTED, EnumSet.of(LabOrderStatus.COLLECTION_PENDING, LabOrderStatus.IN_PROGRESS, LabOrderStatus.CANCELLED));
        ALLOWED_TRANSITIONS.put(LabOrderStatus.COLLECTION_PENDING, EnumSet.of(LabOrderStatus.IN_PROGRESS, LabOrderStatus.CANCELLED));
        ALLOWED_TRANSITIONS.put(LabOrderStatus.IN_PROGRESS, EnumSet.of(LabOrderStatus.COMPLETED, LabOrderStatus.CANCELLED));
        ALLOWED_TRANSITIONS.put(LabOrderStatus.COMPLETED, EnumSet.noneOf(LabOrderStatus.class));
        ALLOWED_TRANSITIONS.put(LabOrderStatus.CANCELLED, EnumSet.noneOf(LabOrderStatus.class));
    }

    private final LabOrderRepository labOrderRepository;
    private final LabOrderStatusHistoryRepository historyRepository;
    private final AuthorizationService authz;
    private final ClinicalAuditService auditService;

    public LabOrder transitionOrder(String orderId, LabOrderStatus targetStatus, String reason) {
        LabOrder order = labOrderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Lab order not found: " + orderId));
        LabOrderStatus current = order.getStatus();
        Set<LabOrderStatus> allowed = ALLOWED_TRANSITIONS.getOrDefault(current, EnumSet.noneOf(LabOrderStatus.class));
        if (!allowed.contains(targetStatus)) {
            throw new BadRequestException("Invalid lab order transition from " + current + " to " + targetStatus);
        }
        User actor = authz.getCurrentUser();
        Instant now = Instant.now();
        order.setStatus(targetStatus);
        if (targetStatus == LabOrderStatus.ACCEPTED) {
            order.setAcceptedAt(now);
            order.setAcceptedByUserId(actor.getId());
        } else if (targetStatus == LabOrderStatus.CANCELLED) {
            order.setCancelledAt(now);
            order.setCancelledByUserId(actor.getId());
            order.setCancellationReason(reason);
        }
        order.setUpdatedAt(now);
        LabOrder saved = labOrderRepository.save(order);
        historyRepository.save(LabOrderStatusHistory.builder()
                .labOrderId(saved.getId())
                .fromStatus(current)
                .toStatus(targetStatus)
                .reason(reason)
                .changedByUserId(actor.getId())
                .changedAt(now)
                .build());
        if (targetStatus == LabOrderStatus.CANCELLED) {
            auditService.audit(saved.getPatientId(), "LabOrder", saved.getId(),
                    ClinicalAuditAction.LAB_ORDER_CANCELLED, "SUCCESS", null, reason);
        }
        return saved;
    }

    public List<LabOrderStatusHistory> getOrderHistory(String orderId) {
        return historyRepository.findByLabOrderIdOrderByChangedAtDesc(orderId);
    }
}
