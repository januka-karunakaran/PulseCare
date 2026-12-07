package com.hospital.backend.controller;

import com.hospital.backend.model.PerformedImagingExam;
import com.hospital.backend.service.TechnologistWorklistService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/radiology/technologist")
@RequiredArgsConstructor
public class TechnologistWorklistController {

    private final TechnologistWorklistService worklistService;

    @PostMapping("/{orderId}/perform")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF', 'LAB_TECHNICIAN')")
    public ResponseEntity<PerformedImagingExam> perform(
            @PathVariable String orderId,
            @RequestParam(required = false) String procedureNotes,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED).body(worklistService.markPerformed(orderId, procedureNotes, actor));
    }
}
