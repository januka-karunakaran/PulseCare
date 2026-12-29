package com.hospital.backend.controller.supplychain;

import com.hospital.backend.enums.supplychain.ReturnDisposition;
import com.hospital.backend.model.supplychain.DepartmentStockReturn;
import com.hospital.backend.service.supplychain.DepartmentStockReturnService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/supply-chain/department-returns")
@RequiredArgsConstructor
public class DepartmentStockReturnController {

    private final DepartmentStockReturnService returnService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'LAB_TECH')")
    public ResponseEntity<List<DepartmentStockReturn>> list(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId) {
        return ResponseEntity.ok(returnService.list(facilityId));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'LAB_TECH')")
    public ResponseEntity<DepartmentStockReturn> submit(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @RequestBody DepartmentStockReturn req,
            Authentication auth) {
        String actor = auth != null ? auth.getName() : "SYSTEM";
        return ResponseEntity.ok(returnService.submitReturn(facilityId, req, actor));
    }

    @PostMapping("/{id}/inspect")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<DepartmentStockReturn> inspect(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @PathVariable String id,
            @RequestParam ReturnDisposition decision,
            @RequestParam(required = false) String notes,
            Authentication auth) {
        String actor = auth != null ? auth.getName() : "SYSTEM";
        return ResponseEntity.ok(returnService.inspectReturn(facilityId, id, decision, notes, actor, "ROLE_STAFF"));
    }
}
