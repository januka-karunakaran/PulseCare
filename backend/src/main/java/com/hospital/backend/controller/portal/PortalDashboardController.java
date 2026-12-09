package com.hospital.backend.controller.portal;

import com.hospital.backend.service.portal.PortalDashboardService;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/portal/dashboard")
@RequiredArgsConstructor
public class PortalDashboardController {

    private final PortalDashboardService dashboardService;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public Map<String, Object> getDashboard(
            Authentication authentication,
            @RequestParam String patientId,
            @RequestParam(defaultValue = "DEFAULT") String facilityId) {
        return dashboardService.getDashboardSummary(authentication.getName(), patientId, facilityId);
    }
}
