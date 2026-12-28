package com.hospital.backend.controller.interop;

import com.hospital.backend.dto.interop.RegisterExternalSystemRequest;
import com.hospital.backend.model.interop.ExternalSystemRegistration;
import com.hospital.backend.service.interop.ExternalSystemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/interop/systems")
@RequiredArgsConstructor
public class ExternalSystemController {

    private final ExternalSystemService systemService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ExternalSystemRegistration> register(@Valid @RequestBody RegisterExternalSystemRequest request) {
        return new ResponseEntity<>(systemService.registerSystem(request), HttpStatus.CREATED);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_TECH')")
    public ResponseEntity<List<ExternalSystemRegistration>> listAll() {
        return ResponseEntity.ok(systemService.listSystems());
    }
}
