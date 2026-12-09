package com.hospital.backend.controller.quality;

import com.hospital.backend.model.quality.SafetyIncidentReport;
import com.hospital.backend.service.quality.SafetyIncidentService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/safety/incidents")
@RequiredArgsConstructor
public class SafetyIncidentController {

    private final SafetyIncidentService service;

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public SafetyIncidentReport submit(@RequestBody SafetyIncidentReport report, Authentication auth) {
        report.setReporterStaffId(auth.getName());
        return service.submit(report);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','QUALITY_OFFICER','SAFETY_OFFICER')")
    public List<SafetyIncidentReport> list(@RequestParam(defaultValue = "DEFAULT") String facilityId) {
        return service.listByFacility(facilityId);
    }
}
