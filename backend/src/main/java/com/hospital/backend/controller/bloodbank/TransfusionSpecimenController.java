package com.hospital.backend.controller.bloodbank;

import com.hospital.backend.model.bloodbank.TransfusionSpecimenCustody;
import com.hospital.backend.service.bloodbank.TransfusionSpecimenService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/blood-bank/specimens")
@RequiredArgsConstructor
public class TransfusionSpecimenController {
    private final TransfusionSpecimenService specimenService;

    @PostMapping
    @PreAuthorize("hasAnyRole('NURSE','DOCTOR','LAB_TECH','BLOOD_BANK_TECH')")
    public ResponseEntity<TransfusionSpecimenCustody> record(@RequestBody TransfusionSpecimenCustody specimen) {
        return ResponseEntity.ok(specimenService.recordSpecimen(specimen));
    }
}
