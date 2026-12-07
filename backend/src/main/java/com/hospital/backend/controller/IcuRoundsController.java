package com.hospital.backend.controller;

import com.hospital.backend.model.IcuRoundsNote;
import com.hospital.backend.service.IcuRoundsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/icu/rounds")
@RequiredArgsConstructor
public class IcuRoundsController {

    private final IcuRoundsService roundsService;

    @PostMapping("/{encounterId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<IcuRoundsNote> sign(
            @PathVariable String encounterId,
            @RequestBody String dailyGoals,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED).body(roundsService.signRoundsNote(encounterId, dailyGoals, actor));
    }
}
