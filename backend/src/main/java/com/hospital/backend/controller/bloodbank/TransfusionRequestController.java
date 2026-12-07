package com.hospital.backend.controller.bloodbank;

import com.hospital.backend.model.bloodbank.TransfusionRequest;
import com.hospital.backend.service.bloodbank.TransfusionRequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/blood-bank/requests")
@RequiredArgsConstructor
public class TransfusionRequestController {
    private final TransfusionRequestService requestService;

    @PostMapping
    @PreAuthorize("hasAnyRole('DOCTOR','TRANSFUSION_OFFICER','ADMIN')")
    public ResponseEntity<TransfusionRequest> create(@RequestBody TransfusionRequest req) {
        return ResponseEntity.ok(requestService.createRequest(req));
    }

    @GetMapping("/patient/{patientId}")
    @PreAuthorize("hasAnyRole('DOCTOR','NURSE','BLOOD_BANK_TECH','TRANSFUSION_OFFICER','ADMIN')")
    public ResponseEntity<List<TransfusionRequest>> listByPatient(@PathVariable String patientId) {
        return ResponseEntity.ok(requestService.getForPatient(patientId, null, true));
    }
}
