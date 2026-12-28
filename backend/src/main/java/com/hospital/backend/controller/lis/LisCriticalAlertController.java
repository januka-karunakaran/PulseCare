package com.hospital.backend.controller.lis;

import com.hospital.backend.enums.OutboxChannel;
import com.hospital.backend.model.lis.CriticalResultAlert;
import com.hospital.backend.service.lis.LisCriticalCommunicationService;
import com.hospital.backend.service.lis.LisCriticalIdentificationService;
import com.hospital.backend.service.lis.LisCriticalResolutionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/lis/critical-alerts")
@RequiredArgsConstructor
public class LisCriticalAlertController {

    private final LisCriticalIdentificationService identificationService;
    private final LisCriticalCommunicationService communicationService;
    private final LisCriticalResolutionService resolutionService;

    @PostMapping("/evaluate/{resultId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LAB_TECH', 'DOCTOR')")
    public ResponseEntity<Map<String, Object>> evaluateResult(@PathVariable String resultId) {
        return identificationService.evaluateResult(resultId)
                .<ResponseEntity<Map<String, Object>>>map(alert -> ResponseEntity.ok(Map.of(
                        "critical", true,
                        "alert", alert)))
                .orElseGet(() -> ResponseEntity.ok(Map.of(
                        "critical", false,
                        "status", "NO_CRITICAL_THRESHOLD_TRIGGERED")));
    }

    @GetMapping("/open")
    @PreAuthorize("hasAnyRole('ADMIN', 'LAB_TECH', 'DOCTOR')")
    public ResponseEntity<List<CriticalResultAlert>> getOpenAlerts() {
        return ResponseEntity.ok(identificationService.getOpenAlerts());
    }

    @PostMapping("/{alertId}/notify")
    @PreAuthorize("hasAnyRole('ADMIN', 'LAB_TECH', 'DOCTOR')")
    public ResponseEntity<CriticalResultAlert> notifyClinician(
            @PathVariable String alertId,
            @RequestParam String recipientUserId,
            @RequestParam(defaultValue = "IN_APP") OutboxChannel channel
    ) {
        return ResponseEntity.ok(communicationService.queueNotification(alertId, recipientUserId, channel));
    }

    @PostMapping("/{alertId}/delivery-status")
    @PreAuthorize("hasAnyRole('ADMIN', 'LAB_TECH', 'DOCTOR')")
    public ResponseEntity<CriticalResultAlert> recordDeliveryOutcome(
            @PathVariable String alertId,
            @RequestParam String outboxId,
            @RequestParam boolean delivered,
            @RequestParam(required = false) String notes
    ) {
        return ResponseEntity.ok(communicationService.recordDeliveryOutcome(alertId, outboxId, delivered, notes));
    }

    @PostMapping("/{alertId}/acknowledge")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<CriticalResultAlert> acknowledge(
            @PathVariable String alertId,
            @RequestParam(required = false) String notes
    ) {
        return ResponseEntity.ok(resolutionService.acknowledgeAlert(alertId, notes));
    }

    @PostMapping("/{alertId}/escalate")
    @PreAuthorize("hasAnyRole('ADMIN', 'LAB_TECH', 'DOCTOR')")
    public ResponseEntity<CriticalResultAlert> escalate(
            @PathVariable String alertId,
            @RequestParam String escalateToUserId,
            @RequestParam(required = false) String reason
    ) {
        return ResponseEntity.ok(resolutionService.escalateAlert(alertId, escalateToUserId, reason));
    }

    @PostMapping("/{alertId}/resolve")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<CriticalResultAlert> resolve(@PathVariable String alertId) {
        return ResponseEntity.ok(resolutionService.resolveAlert(alertId));
    }
}
