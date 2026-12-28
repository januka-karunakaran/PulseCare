package com.hospital.backend.controller.lis;

import com.hospital.backend.dto.lis.AnalyzerProviderStatusDto;
import com.hospital.backend.service.lis.LabAnalyzerGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/lis/analyzers")
@RequiredArgsConstructor
public class LisAnalyzerController {

    private final LabAnalyzerGateway analyzerGateway;

    @GetMapping("/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'LAB_TECH', 'DOCTOR')")
    public ResponseEntity<AnalyzerProviderStatusDto> getStatus() {
        return ResponseEntity.ok(analyzerGateway.getStatus());
    }

    @PostMapping("/dispatch")
    @PreAuthorize("hasAnyRole('ADMIN', 'LAB_TECH')")
    public ResponseEntity<Map<String, Object>> dispatch(
            @RequestParam String instrumentId,
            @RequestParam String labOrderId
    ) {
        boolean accepted = analyzerGateway.dispatchOrder(instrumentId, labOrderId);
        return ResponseEntity.ok(Map.of("accepted", accepted, "instrumentId", instrumentId, "labOrderId", labOrderId));
    }
}
