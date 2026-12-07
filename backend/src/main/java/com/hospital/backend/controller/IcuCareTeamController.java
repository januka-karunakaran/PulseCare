package com.hospital.backend.controller;

import com.hospital.backend.model.IcuCareTeamAssignment;
import com.hospital.backend.service.IcuCareTeamService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/icu/care-team")
@RequiredArgsConstructor
public class IcuCareTeamController {

    private final IcuCareTeamService careTeamService;

    @PostMapping("/{encounterId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<IcuCareTeamAssignment> assign(
            @PathVariable String encounterId,
            @RequestParam String staffId,
            @RequestParam String role,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(careTeamService.assignMember(encounterId, staffId, role, actor));
    }
}
