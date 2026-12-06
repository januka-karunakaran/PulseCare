package com.hospital.backend.controller;

import com.hospital.backend.model.EdConsultRequest;
import com.hospital.backend.service.EdConsultService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ed/consults")
@RequiredArgsConstructor
public class EdConsultController {

    private final EdConsultService consultService;

    @PostMapping("/{visitId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<EdConsultRequest> request(
            @PathVariable String visitId,
            @RequestParam String specialty,
            @RequestParam String reason,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED).body(consultService.requestConsult(visitId, specialty, reason, actor));
    }

    @PostMapping("/{consultId}/accept")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<EdConsultRequest> accept(@PathVariable String consultId, Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.ok(consultService.acceptConsult(consultId, actor));
    }
}
