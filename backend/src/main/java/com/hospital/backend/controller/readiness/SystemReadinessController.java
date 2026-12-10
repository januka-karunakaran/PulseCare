package com.hospital.backend.controller.readiness;

import com.hospital.backend.service.readiness.SystemReadinessAuditService;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/readiness")
@RequiredArgsConstructor
public class SystemReadinessController {

    private final SystemReadinessAuditService auditService;

    @GetMapping("/status")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, String> getStatus() {
        return auditService.getModuleReadinessSnapshot();
    }
}
