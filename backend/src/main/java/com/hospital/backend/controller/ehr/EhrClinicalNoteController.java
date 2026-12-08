package com.hospital.backend.controller.ehr;

import com.hospital.backend.model.ehr.EhrClinicalNote;
import com.hospital.backend.service.ehr.EhrClinicalNoteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ehr/notes")
@RequiredArgsConstructor
public class EhrClinicalNoteController {
    private final EhrClinicalNoteService noteService;

    @PostMapping
    @PreAuthorize("hasAnyRole('DOCTOR','NURSE')")
    public ResponseEntity<EhrClinicalNote> createDraft(@RequestBody EhrClinicalNote note) {
        return ResponseEntity.ok(noteService.createDraft(note));
    }
}
