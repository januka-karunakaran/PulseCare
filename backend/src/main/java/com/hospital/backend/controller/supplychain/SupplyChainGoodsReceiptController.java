package com.hospital.backend.controller.supplychain;

import com.hospital.backend.model.supplychain.SupplyChainGoodsReceipt;
import com.hospital.backend.service.supplychain.SupplyChainGoodsPostingService;
import com.hospital.backend.service.supplychain.SupplyChainGoodsReceiptService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/supply-chain/goods-receipts")
@RequiredArgsConstructor
public class SupplyChainGoodsReceiptController {

    private final SupplyChainGoodsReceiptService grnService;
    private final SupplyChainGoodsPostingService postingService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<List<SupplyChainGoodsReceipt>> list(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId) {
        return ResponseEntity.ok(grnService.list(facilityId));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<SupplyChainGoodsReceipt> recordReceipt(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @RequestBody SupplyChainGoodsReceipt req,
            Authentication auth) {
        String actor = auth != null ? auth.getName() : "SYSTEM";
        return ResponseEntity.ok(grnService.recordReceipt(facilityId, req, actor));
    }

    @PostMapping("/{id}/inspect")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<SupplyChainGoodsReceipt> inspect(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @PathVariable String id,
            @RequestBody List<SupplyChainGoodsReceipt.GoodsReceiptLine> lines,
            @RequestParam(required = false) String notes,
            Authentication auth) {
        String actor = auth != null ? auth.getName() : "SYSTEM";
        return ResponseEntity.ok(grnService.inspectReceipt(facilityId, id, lines, notes, actor));
    }

    @PostMapping("/{id}/post")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<SupplyChainGoodsReceipt> postToStock(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @PathVariable String id,
            @RequestParam(required = false) String supplierInvoiceRef,
            @RequestParam(required = false) BigDecimal invoiceTotalLkr,
            Authentication auth) {
        String actor = auth != null ? auth.getName() : "SYSTEM";
        return ResponseEntity.ok(postingService.postVerifiedReceiptToStock(
                facilityId, id, supplierInvoiceRef, invoiceTotalLkr, actor, "ROLE_STAFF"));
    }
}
