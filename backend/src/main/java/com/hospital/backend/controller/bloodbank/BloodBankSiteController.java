package com.hospital.backend.controller.bloodbank;

import com.hospital.backend.model.bloodbank.BloodBankSite;
import com.hospital.backend.service.bloodbank.BloodBankSiteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/blood-bank/sites")
@RequiredArgsConstructor
public class BloodBankSiteController {
    private final BloodBankSiteService siteService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BloodBankSite> createSite(@RequestBody BloodBankSite site) {
        return ResponseEntity.ok(siteService.createSite(site));
    }

    @GetMapping("/facility/{facilityId}")
    @PreAuthorize("hasAnyRole('ADMIN','BLOOD_BANK_TECH','TRANSFUSION_OFFICER','DOCTOR')")
    public ResponseEntity<List<BloodBankSite>> getSites(@PathVariable String facilityId) {
        return ResponseEntity.ok(siteService.getSitesForFacility(facilityId));
    }
}
