package com.hospital.backend.controller.transport;

import com.hospital.backend.dto.transport.TransportAnalyticsSummaryDTO;
import com.hospital.backend.service.transport.TransportAnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/transport/analytics")
@RequiredArgsConstructor
public class TransportAnalyticsController {
    private final TransportAnalyticsService analyticsService;

    @GetMapping("/summary")
    @PreAuthorize("hasAnyRole('ADMIN','DISPATCHER','FLEET_MANAGER')")
    public ResponseEntity<TransportAnalyticsSummaryDTO> getSummary() {
        return ResponseEntity.ok(analyticsService.getSummary());
    }
}
