package com.hospital.backend.controller.interop;

import com.hospital.backend.dto.interop.ConfigureEndpointRequest;
import com.hospital.backend.model.interop.IntegrationEndpoint;
import com.hospital.backend.service.interop.IntegrationEndpointService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/interop/endpoints")
@RequiredArgsConstructor
public class IntegrationEndpointController {

    private final IntegrationEndpointService endpointService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<IntegrationEndpoint> configure(@Valid @RequestBody ConfigureEndpointRequest request) {
        return new ResponseEntity<>(endpointService.configureEndpoint(request), HttpStatus.CREATED);
    }

    @PostMapping("/{id}/health")
    @PreAuthorize("hasAnyRole('ADMIN', 'LAB_TECH')")
    public ResponseEntity<IntegrationEndpoint> recordHealth(
            @PathVariable String id,
            @RequestParam String status
    ) {
        return ResponseEntity.ok(endpointService.recordHealthCheck(id, status));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_TECH')")
    public ResponseEntity<List<IntegrationEndpoint>> listAll() {
        return ResponseEntity.ok(endpointService.listAll());
    }
}
