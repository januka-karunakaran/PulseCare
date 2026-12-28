package com.hospital.backend.controller.interop;

import com.hospital.backend.dto.interop.Hl7GatewayStatusDto;
import com.hospital.backend.service.interop.hl7.Hl7TransportGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/interop/hl7")
@RequiredArgsConstructor
public class Hl7Controller {

    private final Hl7TransportGateway hl7Gateway;

    @GetMapping("/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_TECH')")
    public ResponseEntity<Hl7GatewayStatusDto> getStatus() {
        return ResponseEntity.ok(hl7Gateway.getStatus());
    }
}
