package com.hospital.backend.controller.bloodbank;

import com.hospital.backend.model.bloodbank.RestrictedDonorReference;
import com.hospital.backend.service.bloodbank.RestrictedDonorReferenceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/blood-bank/donors")
@RequiredArgsConstructor
public class RestrictedDonorReferenceController {
    private final RestrictedDonorReferenceService donorService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','TRANSFUSION_OFFICER')")
    public ResponseEntity<RestrictedDonorReference> register(@RequestBody RestrictedDonorReference ref) {
        return ResponseEntity.ok(donorService.registerReference(ref));
    }

    @GetMapping("/{donorToken}")
    @PreAuthorize("hasAnyRole('ADMIN','TRANSFUSION_OFFICER')")
    public ResponseEntity<RestrictedDonorReference> get(@PathVariable String donorToken) {
        return ResponseEntity.ok(donorService.getByToken(donorToken));
    }
}
