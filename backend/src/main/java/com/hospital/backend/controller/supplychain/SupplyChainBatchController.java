package com.hospital.backend.controller.supplychain;

import com.hospital.backend.model.supplychain.SupplyChainBatch;
import com.hospital.backend.service.supplychain.SupplyChainBatchService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/supply-chain/batches")
@RequiredArgsConstructor
public class SupplyChainBatchController {

    private final SupplyChainBatchService batchService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'LAB_TECH')")
    public ResponseEntity<List<SupplyChainBatch>> listBatches(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @RequestParam String itemId,
            @RequestParam String locationId) {
        return ResponseEntity.ok(batchService.listByItemAndLocation(facilityId, itemId, locationId));
    }

    @GetMapping("/lookup/{batchNumber}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'LAB_TECH')")
    public ResponseEntity<List<SupplyChainBatch>> lookupByBatchNumber(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @PathVariable String batchNumber) {
        return ResponseEntity.ok(batchService.findByBatchNumber(facilityId, batchNumber));
    }
}
