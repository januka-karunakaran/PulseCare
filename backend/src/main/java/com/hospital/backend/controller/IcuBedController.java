package com.hospital.backend.controller;

import com.hospital.backend.model.IcuBed;
import com.hospital.backend.service.IcuBedService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/icu/beds")
@RequiredArgsConstructor
public class IcuBedController {

    private final IcuBedService bedService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<IcuBed> registerBed(
            @RequestParam String siteId,
            @RequestParam String unitCode,
            @RequestParam String bedCode,
            @RequestParam(defaultValue = "false") boolean ventilatorReady,
            @RequestParam(defaultValue = "false") boolean isolationBed) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(bedService.registerBed(siteId, unitCode, bedCode, ventilatorReady, isolationBed));
    }
}
