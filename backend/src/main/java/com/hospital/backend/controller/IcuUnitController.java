package com.hospital.backend.controller;

import com.hospital.backend.model.IcuUnit;
import com.hospital.backend.service.IcuUnitService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/icu/units")
@RequiredArgsConstructor
public class IcuUnitController {

    private final IcuUnitService icuUnitService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<IcuUnit> createUnit(
            @RequestParam String siteId,
            @RequestParam String unitCode,
            @RequestParam String name,
            @RequestParam int capacity,
            @RequestParam(defaultValue = "false") boolean isolationCapable) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(icuUnitService.createUnit(siteId, unitCode, name, capacity, isolationCapable));
    }
}
