package com.hospital.backend.controller.lis;

import com.hospital.backend.dto.lis.AnalyzerProviderStatusDto;
import com.hospital.backend.dto.lis.AnalyzerResultMessageRequest;
import com.hospital.backend.model.lis.AnalyzerMessageRecord;
import com.hospital.backend.service.lis.LabAnalyzerGateway;
import com.hospital.backend.service.lis.LisAnalyzerMessageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/lis/analyzers")
@RequiredArgsConstructor
public class LisAnalyzerController {

    private final LabAnalyzerGateway analyzerGateway;
    private final LisAnalyzerMessageService messageService;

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

    @PostMapping("/messages")
    @PreAuthorize("hasAnyRole('ADMIN', 'LAB_TECH')")
    public ResponseEntity<AnalyzerMessageRecord> ingestMessage(@Valid @RequestBody AnalyzerResultMessageRequest request) {
        return ResponseEntity.ok(messageService.processMessage(request));
    }

    @GetMapping("/messages")
    @PreAuthorize("hasAnyRole('ADMIN', 'LAB_TECH', 'DOCTOR')")
    public ResponseEntity<List<AnalyzerMessageRecord>> getRecentMessages() {
        return ResponseEntity.ok(messageService.getRecentMessages());
    }
}
