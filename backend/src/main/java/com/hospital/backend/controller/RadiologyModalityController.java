package com.hospital.backend.controller;

import com.hospital.backend.model.RadiologyModality;
import com.hospital.backend.service.RadiologyModalityService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/radiology/modalities")
@RequiredArgsConstructor
public class RadiologyModalityController {

    private final RadiologyModalityService modalityService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RadiologyModality> register(
            @RequestParam String siteId,
            @RequestParam String roomCode,
            @RequestParam String modalityType) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(modalityService.registerModality(siteId, roomCode, modalityType));
    }
}
