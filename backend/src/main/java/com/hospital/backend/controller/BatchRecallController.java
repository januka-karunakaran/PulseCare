package com.hospital.backend.controller;

import com.hospital.backend.dto.procurement.*;
import com.hospital.backend.enums.RecallStatus;
import com.hospital.backend.service.BatchRecallService;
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
@RequestMapping("/api/pharmacy/recalls")
@RequiredArgsConstructor
public class BatchRecallController {

    private final BatchRecallService recallService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BatchRecallResponseDTO> initiateRecall(@Valid @RequestBody InitiateRecallRequest request) {
        BatchRecallResponseDTO created = recallService.initiateRecall(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PostMapping("/{id}/resolve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BatchRecallResponseDTO> resolveRecall(
            @PathVariable String id,
            @RequestParam(required = false) String resolutionNotes
    ) {
        return ResponseEntity.ok(recallService.resolveRecall(id, resolutionNotes));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<BatchRecallResponseDTO> getRecallById(@PathVariable String id) {
        return ResponseEntity.ok(recallService.getRecallById(id));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<Page<BatchRecallResponseDTO>> listRecalls(
            @RequestParam(required = false) RecallStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction
    ) {
        Sort sort = direction.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        PageRequest pageRequest = PageRequest.of(page, Math.min(size, 100), sort);
        return ResponseEntity.ok(recallService.listRecalls(status, pageRequest));
    }

    @PostMapping("/dispose")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DisposalRecordResponseDTO> disposeStock(@Valid @RequestBody DisposeStockRequest request) {
        DisposalRecordResponseDTO record = recallService.disposeStock(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(record);
    }
}
