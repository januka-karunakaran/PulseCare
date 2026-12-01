package com.hospital.backend.controller;

import com.hospital.backend.dto.procurement.GoodsReceiptResponseDTO;
import com.hospital.backend.dto.procurement.ReceiveGoodsRequest;
import com.hospital.backend.service.GoodsReceiptService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pharmacy/goods-receipts")
@RequiredArgsConstructor
public class GoodsReceiptController {

    private final GoodsReceiptService grnService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<GoodsReceiptResponseDTO> receiveGoods(@Valid @RequestBody ReceiveGoodsRequest request) {
        GoodsReceiptResponseDTO received = grnService.receiveGoods(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(received);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<Page<GoodsReceiptResponseDTO>> listGoodsReceipts(
            @RequestParam(required = false) String purchaseOrderId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "receivedAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction
    ) {
        Sort sort = direction.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        PageRequest pageRequest = PageRequest.of(page, Math.min(size, 100), sort);
        return ResponseEntity.ok(grnService.listGoodsReceipts(purchaseOrderId, pageRequest));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<GoodsReceiptResponseDTO> getGoodsReceiptById(@PathVariable String id) {
        return ResponseEntity.ok(grnService.getGoodsReceiptById(id));
    }

    @GetMapping("/number/{grnNumber}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<GoodsReceiptResponseDTO> getGoodsReceiptByNumber(@PathVariable String grnNumber) {
        return ResponseEntity.ok(grnService.getGoodsReceiptByNumber(grnNumber));
    }
}
