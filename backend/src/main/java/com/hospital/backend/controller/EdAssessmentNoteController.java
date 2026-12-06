package com.hospital.backend.controller;

import com.hospital.backend.model.EdAssessmentNote;
import com.hospital.backend.service.EdAssessmentNoteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ed/notes")
@RequiredArgsConstructor
public class EdAssessmentNoteController {

    private final EdAssessmentNoteService noteService;

    @PostMapping("/{visitId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<EdAssessmentNote> signNote(
            @PathVariable String visitId,
            @RequestBody String clinicalText,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED).body(noteService.createAndSignNote(visitId, clinicalText, actor));
    }
}
