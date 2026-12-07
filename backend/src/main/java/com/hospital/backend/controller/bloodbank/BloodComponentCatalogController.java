package com.hospital.backend.controller.bloodbank;

import com.hospital.backend.model.bloodbank.BloodComponentCatalog;
import com.hospital.backend.service.bloodbank.BloodComponentCatalogService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/blood-bank/components")
@RequiredArgsConstructor
public class BloodComponentCatalogController {
    private final BloodComponentCatalogService catalogService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BloodComponentCatalog> create(@RequestBody BloodComponentCatalog component) {
        return ResponseEntity.ok(catalogService.createComponent(component));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','BLOOD_BANK_TECH','TRANSFUSION_OFFICER','DOCTOR')")
    public ResponseEntity<List<BloodComponentCatalog>> list() {
        return ResponseEntity.ok(catalogService.listAll());
    }
}
