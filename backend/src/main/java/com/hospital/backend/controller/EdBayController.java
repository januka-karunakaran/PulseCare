package com.hospital.backend.controller;

import com.hospital.backend.model.EdBay;
import com.hospital.backend.service.EdBayService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ed/bays")
@RequiredArgsConstructor
public class EdBayController {

    private final EdBayService edBayService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<EdBay> createBay(
            @RequestParam String siteId,
            @RequestParam String zoneCode,
            @RequestParam String bayCode) {
        return ResponseEntity.status(HttpStatus.CREATED).body(edBayService.createBay(siteId, zoneCode, bayCode));
    }
}
