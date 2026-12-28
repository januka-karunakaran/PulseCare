package com.hospital.backend.controller.interop;

import com.hospital.backend.dto.interop.RegisterExternalOrganizationRequest;
import com.hospital.backend.enums.interop.InteropIntegrationStatus;
import com.hospital.backend.model.interop.ExternalHealthcareOrganization;
import com.hospital.backend.service.interop.ExternalOrganizationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/interop/organizations")
@RequiredArgsConstructor
public class ExternalOrganizationController {

    private final ExternalOrganizationService organizationService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ExternalHealthcareOrganization> register(
            @Valid @RequestBody RegisterExternalOrganizationRequest request
    ) {
        return new ResponseEntity<>(organizationService.register(request), HttpStatus.CREATED);
    }

    @PostMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ExternalHealthcareOrganization> updateStatus(
            @PathVariable String id,
            @RequestParam InteropIntegrationStatus status
    ) {
        return ResponseEntity.ok(organizationService.updateStatus(id, status));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_TECH')")
    public ResponseEntity<List<ExternalHealthcareOrganization>> listAll() {
        return ResponseEntity.ok(organizationService.listAll());
    }
}
