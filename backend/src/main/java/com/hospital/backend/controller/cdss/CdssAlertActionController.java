package com.hospital.backend.controller.cdss;

import com.hospital.backend.enums.cdss.CdssRiskLevel;
import com.hospital.backend.model.cdss.CdssAlert;
import com.hospital.backend.model.cdss.CdssClinicalOverride;
import com.hospital.backend.model.cdss.CdssEscalationRecord;
import com.hospital.backend.service.cdss.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/cdss/alerts")
@RequiredArgsConstructor
public class CdssAlertActionController {

    private final CdssAlertAssignmentService assignmentService;
    private final CdssAlertAcknowledgementService acknowledgementService;
    private final CdssEscalationService escalationService;
    private final CdssOverrideService overrideService;
    private final CdssResolutionService resolutionService;

    @PostMapping("/{alertId}/assign")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<CdssAlert> assign(
            @PathVariable String alertId,
            @RequestBody Map<String, String> body,
            Authentication auth) {
        return ResponseEntity.ok(assignmentService.assign(
                alertId, body.get("targetUserId"), body.get("targetTeam"), actor(auth)));
    }

    @PostMapping("/{alertId}/acknowledge")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<CdssAlert> acknowledge(
            @PathVariable String alertId,
            @RequestBody(required = false) Map<String, String> body,
            Authentication auth) {
        String notes = body != null ? body.get("notes") : null;
        return ResponseEntity.ok(acknowledgementService.acknowledge(alertId, actor(auth), notes));
    }

    @PostMapping("/{alertId}/escalate")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<CdssEscalationRecord> escalate(
            @PathVariable String alertId,
            @RequestBody Map<String, String> body,
            Authentication auth) {
        return ResponseEntity.ok(escalationService.escalate(
                alertId, body.get("target"), actor(auth), body.get("reason")));
    }

    @PostMapping("/{alertId}/override")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<CdssClinicalOverride> override(
            @PathVariable String alertId,
            @RequestBody Map<String, String> body,
            Authentication auth) {
        CdssRiskLevel level = body.get("overriddenRiskLevel") != null
                ? CdssRiskLevel.valueOf(body.get("overriddenRiskLevel"))
                : null;
        return ResponseEntity.ok(overrideService.overrideAlert(
                alertId, level, body.get("reason"), actor(auth)));
    }

    @PostMapping("/{alertId}/resolve")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<CdssAlert> resolve(
            @PathVariable String alertId,
            @RequestBody Map<String, String> body,
            Authentication auth) {
        return ResponseEntity.ok(resolutionService.resolve(alertId, body.get("reason"), actor(auth)));
    }

    private String actor(Authentication auth) {
        return auth != null ? auth.getName() : "system";
    }
}
