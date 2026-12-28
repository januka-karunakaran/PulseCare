package com.hospital.backend.controller.interop;

import com.hospital.backend.dto.interop.Hl7GatewayStatusDto;
import com.hospital.backend.dto.interop.ParsedHl7Message;
import com.hospital.backend.service.interop.hl7.Hl7MessageParserService;
import com.hospital.backend.service.interop.hl7.Hl7TransportGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/interop/hl7")
@RequiredArgsConstructor
public class Hl7Controller {

    private final Hl7TransportGateway hl7Gateway;
    private final Hl7MessageParserService parserService;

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
}
