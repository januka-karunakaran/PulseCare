package com.hospital.backend.controller.ehr;

import com.hospital.backend.model.ehr.EhrRecordIndex;
import com.hospital.backend.service.ehr.EhrRecordIndexService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ehr/records")
@RequiredArgsConstructor
public class EhrRecordIndexController {
    private final EhrRecordIndexService indexService;

    @GetMapping("/patient/{patientId}")
    @PreAuthorize("hasAnyRole('DOCTOR','NURSE','ADMIN')")
    public ResponseEntity<EhrRecordIndex> getByPatient(@PathVariable String patientId) {
        return ResponseEntity.ok(indexService.getScoped(patientId, null, true));
    }
}
