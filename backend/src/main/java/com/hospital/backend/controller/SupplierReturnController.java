package com.hospital.backend.controller;

import com.hospital.backend.dto.procurement.CreateSupplierReturnRequest;
import com.hospital.backend.dto.procurement.SupplierReturnResponseDTO;
import com.hospital.backend.service.SupplierReturnService;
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
@RequestMapping("/api/pharmacy/returns")
@RequiredArgsConstructor
public class SupplierReturnController {

    private final SupplierReturnService returnService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<SupplierReturnResponseDTO> createReturn(@Valid @RequestBody CreateSupplierReturnRequest request) {
        SupplierReturnResponseDTO created = returnService.createSupplierReturn(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PostMapping("/{id}/dispatch")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SupplierReturnResponseDTO> dispatchReturn(@PathVariable String id) {
        return ResponseEntity.ok(returnService.dispatchSupplierReturn(id));
    }

    @PostMapping("/{id}/complete")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SupplierReturnResponseDTO> completeReturn(
            @PathVariable String id,
            @RequestParam(required = false) String creditNoteReference
    ) {
        return ResponseEntity.ok(returnService.completeSupplierReturn(id, creditNoteReference));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<SupplierReturnResponseDTO> getReturnById(@PathVariable String id) {
        return ResponseEntity.ok(returnService.getSupplierReturnById(id));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<Page<SupplierReturnResponseDTO>> listReturns(
            @RequestParam(required = false) String supplierId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction
    ) {
        Sort sort = direction.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        PageRequest pageRequest = PageRequest.of(page, Math.min(size, 100), sort);
        return ResponseEntity.ok(returnService.listSupplierReturns(supplierId, pageRequest));
    }
}
