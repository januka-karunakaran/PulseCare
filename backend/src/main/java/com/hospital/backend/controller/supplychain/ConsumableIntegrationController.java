package com.hospital.backend.controller.supplychain;

import com.hospital.backend.model.supplychain.DepartmentStockIssue;
import com.hospital.backend.service.supplychain.ConsumableIntegrationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/supply-chain/consumables")
@RequiredArgsConstructor
public class ConsumableIntegrationController {

    private final ConsumableIntegrationService consumableService;

    @PostMapping("/laboratory/issue")
    @PreAuthorize("hasAnyRole('ADMIN', 'LAB_TECH', 'PHARMACIST')")
    public ResponseEntity<DepartmentStockIssue> issueLabConsumables(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @RequestParam String locationId,
            @RequestBody List<DepartmentStockIssue.IssueLine> items,
            Authentication auth) {
        String actor = auth != null ? auth.getName() : "SYSTEM";
        String role = auth != null && !auth.getAuthorities().isEmpty()
                ? auth.getAuthorities().iterator().next().getAuthority().replace("ROLE_", "")
                : "LAB_TECH";
        return ResponseEntity.ok(consumableService.issueLaboratoryConsumables(facilityId, locationId, items, actor, role));
    }

    @GetMapping("/usage")
    @PreAuthorize("hasAnyRole('ADMIN', 'LAB_TECH', 'PHARMACIST')")
    public ResponseEntity<ConsumableIntegrationService.DepartmentUsageSummary> usage(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @RequestParam(defaultValue = "LABORATORY") String department) {
        return ResponseEntity.ok(consumableService.getDepartmentUsageSummary(facilityId, department));
    }
}
