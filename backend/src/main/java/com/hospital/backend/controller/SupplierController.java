package com.hospital.backend.controller;

import com.hospital.backend.dto.procurement.CreateSupplierRequest;
import com.hospital.backend.dto.procurement.SupplierResponseDTO;
import com.hospital.backend.dto.procurement.SupplierStatusUpdateRequest;
import com.hospital.backend.dto.procurement.UpdateSupplierRequest;
import com.hospital.backend.enums.SupplierStatus;
import com.hospital.backend.service.SupplierService;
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
@RequestMapping("/api/pharmacy/suppliers")
@RequiredArgsConstructor
public class SupplierController {

    private final SupplierService supplierService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<SupplierResponseDTO> createSupplier(@Valid @RequestBody CreateSupplierRequest request) {
        SupplierResponseDTO created = supplierService.createSupplier(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<Page<SupplierResponseDTO>> listSuppliers(
            @RequestParam(required = false) SupplierStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction
    ) {
        Sort sort = direction.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        PageRequest pageRequest = PageRequest.of(page, Math.min(size, 100), sort);
        return ResponseEntity.ok(supplierService.listSuppliers(status, search, pageRequest));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<SupplierResponseDTO> getSupplierById(@PathVariable String id) {
        return ResponseEntity.ok(supplierService.getSupplierById(id));
    }

    @GetMapping("/code/{code}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<SupplierResponseDTO> getSupplierByCode(@PathVariable String code) {
        return ResponseEntity.ok(supplierService.getSupplierByCode(code));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<SupplierResponseDTO> updateSupplier(
            @PathVariable String id,
            @Valid @RequestBody UpdateSupplierRequest request
    ) {
        return ResponseEntity.ok(supplierService.updateSupplier(id, request));
    }

    @PostMapping("/{id}/submit")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<SupplierResponseDTO> submitForApproval(@PathVariable String id) {
        return ResponseEntity.ok(supplierService.submitForApproval(id));
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SupplierResponseDTO> approveSupplier(@PathVariable String id) {
        return ResponseEntity.ok(supplierService.approveSupplier(id));
    }

    @PostMapping("/{id}/suspend")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SupplierResponseDTO> suspendSupplier(
            @PathVariable String id,
            @RequestBody(required = false) SupplierStatusUpdateRequest request
    ) {
        String reason = request != null ? request.getReason() : null;
        return ResponseEntity.ok(supplierService.suspendSupplier(id, reason));
    }

    @PostMapping("/{id}/archive")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SupplierResponseDTO> archiveSupplier(@PathVariable String id) {
        return ResponseEntity.ok(supplierService.archiveSupplier(id));
    }
}
