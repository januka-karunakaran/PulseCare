package com.hospital.backend.controller.portal;

import com.hospital.backend.model.portal.PatientPortalAccountLink;
import com.hospital.backend.service.portal.PatientPortalLinkingService;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/portal/links")
@RequiredArgsConstructor
public class PatientPortalLinkingController {

    private final PatientPortalLinkingService linkingService;

    @PostMapping("/request")
    @PreAuthorize("isAuthenticated()")
    public PatientPortalAccountLink requestLink(
            Authentication authentication,
            @RequestBody Map<String, String> body) {
        return linkingService.requestLink(
                authentication.getName(),
                body.get("patientId"),
                body.getOrDefault("facilityId", "DEFAULT"));
    }

    @PostMapping("/{linkId}/verify")
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST','STAFF')")
    public PatientPortalAccountLink verifyLink(
            Authentication authentication,
            @PathVariable String linkId,
            @RequestBody Map<String, String> body) {
        return linkingService.verifyLink(linkId, authentication.getName(), body.get("evidenceRef"));
    }
}
