package com.hospital.backend.controller;

import com.hospital.backend.model.ImagingPrepScreening;
import com.hospital.backend.service.ImagingPrepScreeningService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/radiology/screening")
@RequiredArgsConstructor
public class ImagingPrepScreeningController {

    private final ImagingPrepScreeningService screeningService;

    @PostMapping("/{orderId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<ImagingPrepScreening> record(
            @PathVariable String orderId,
            @RequestParam boolean pregnancyScreened,
            @RequestParam boolean implantScreened,
            @RequestParam boolean contrastAllergyScreened,
            @RequestParam String consentDocRef,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(screeningService.recordScreening(orderId, pregnancyScreened, implantScreened, contrastAllergyScreened, consentDocRef, actor));
    }
}
