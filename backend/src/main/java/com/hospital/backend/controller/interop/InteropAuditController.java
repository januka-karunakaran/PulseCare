package com.hospital.backend.controller.interop;

import com.hospital.backend.model.interop.InteropAuditEvent;
import com.hospital.backend.service.interop.InteropAuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/interop/audit")
@RequiredArgsConstructor
public class InteropAuditController {

    private final InteropAuditService auditService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<InteropAuditEvent>> getRecent() {
        return ResponseEntity.ok(auditService.getRecentEvents());
    }
}
