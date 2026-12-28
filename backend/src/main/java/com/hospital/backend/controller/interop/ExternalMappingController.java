package com.hospital.backend.controller.interop;

import com.hospital.backend.model.interop.ExternalMappingDefinition;
import com.hospital.backend.service.interop.ExternalMappingConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/interop/mappings")
@RequiredArgsConstructor
public class ExternalMappingController {

    private final ExternalMappingConfigService mappingService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ExternalMappingDefinition> createVersion(
            @RequestParam String systemId,
            @RequestParam String resourceType,
            @RequestBody Map<String, String> fieldMappings
    ) {
        return new ResponseEntity<>(mappingService.createVersion(systemId, resourceType, fieldMappings), HttpStatus.CREATED);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_TECH')")
    public ResponseEntity<List<ExternalMappingDefinition>> getMappings(
            @RequestParam String systemId,
            @RequestParam String resourceType
    ) {
        return ResponseEntity.ok(mappingService.getMappings(systemId, resourceType));
    }
}
