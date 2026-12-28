package com.hospital.backend.controller.lis;

import com.hospital.backend.enums.OutboxChannel;
import com.hospital.backend.model.lis.CriticalResultAlert;
import com.hospital.backend.service.lis.LisCriticalCommunicationService;
import com.hospital.backend.service.lis.LisCriticalIdentificationService;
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
}
