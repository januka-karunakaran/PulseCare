package com.hospital.backend.controller.interop;

import com.hospital.backend.dto.interop.InteropHealthSummaryDto;
import com.hospital.backend.service.interop.InteropMonitoringService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/interop/monitoring")
@RequiredArgsConstructor
public class InteropMonitoringController {

    private final InteropMonitoringService monitoringService;

    @GetMapping("/summary")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_TECH')")
    public ResponseEntity<InteropHealthSummaryDto> getSummary() {
        return ResponseEntity.ok(monitoringService.getHealthSummary());
    }
}
