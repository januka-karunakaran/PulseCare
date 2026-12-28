package com.hospital.backend.controller.interop;

import com.hospital.backend.dto.interop.Hl7GatewayStatusDto;
import com.hospital.backend.dto.interop.ParsedHl7Message;
import com.hospital.backend.model.interop.Hl7MessageRecord;
import com.hospital.backend.service.interop.hl7.Hl7InboundProcessingService;
import com.hospital.backend.service.interop.hl7.Hl7MessageParserService;
import com.hospital.backend.service.interop.hl7.Hl7OutboundGenerationService;
import com.hospital.backend.service.interop.hl7.Hl7TransportGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/interop/hl7")
@RequiredArgsConstructor
public class Hl7Controller {

    private final Hl7TransportGateway hl7Gateway;
    private final Hl7MessageParserService parserService;
    private final Hl7InboundProcessingService inboundService;
    private final Hl7OutboundGenerationService outboundService;

    @GetMapping("/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_TECH')")
    public ResponseEntity<Hl7GatewayStatusDto> getStatus() {
        return ResponseEntity.ok(hl7Gateway.getStatus());
    }

    @PostMapping("/parse")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_TECH')")
    public ResponseEntity<ParsedHl7Message> parse(@RequestBody String rawHl7) {
        return ResponseEntity.ok(parserService.parseAndValidate(rawHl7));
    }

    @PostMapping("/inbound")
    @PreAuthorize("hasAnyRole('ADMIN', 'LAB_TECH')")
    public ResponseEntity<Hl7MessageRecord> ingestInbound(
            @RequestParam String sourceOrganizationId,
            @RequestBody String rawHl7
    ) {
        return ResponseEntity.ok(inboundService.processInbound(sourceOrganizationId, rawHl7));
    }

    @GetMapping("/messages")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_TECH')")
    public ResponseEntity<List<Hl7MessageRecord>> recentMessages() {
        return ResponseEntity.ok(inboundService.getRecentMessages());
    }

    @PostMapping("/outbound/lab-results/{resultId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_TECH')")
    public ResponseEntity<Hl7MessageRecord> generateOutboundOru(
            @PathVariable String resultId,
            @RequestParam(defaultValue = "PARTNER") String targetFacility
    ) {
        return ResponseEntity.ok(outboundService.generateOruR01(resultId, targetFacility));
    }
}
