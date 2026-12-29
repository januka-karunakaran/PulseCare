package com.hospital.backend.controller.supplychain;

import com.hospital.backend.model.supplychain.DepartmentStockIssue;
import com.hospital.backend.service.supplychain.DepartmentStockIssueService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/supply-chain/department-issues")
@RequiredArgsConstructor
public class DepartmentStockIssueController {

    private final DepartmentStockIssueService issueService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'LAB_TECH')")
    public ResponseEntity<List<DepartmentStockIssue>> list(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @RequestParam(required = false) String department) {
        return ResponseEntity.ok(issueService.list(facilityId, department));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'LAB_TECH')")
    public ResponseEntity<DepartmentStockIssue> issue(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @RequestBody DepartmentStockIssue req,
            Authentication auth) {
        String actor = auth != null ? auth.getName() : "SYSTEM";
        String role = auth != null && !auth.getAuthorities().isEmpty()
                ? auth.getAuthorities().iterator().next().getAuthority().replace("ROLE_", "")
                : "ADMIN";
        return ResponseEntity.ok(issueService.issueToDepartment(facilityId, req, actor, role));
    }
}
