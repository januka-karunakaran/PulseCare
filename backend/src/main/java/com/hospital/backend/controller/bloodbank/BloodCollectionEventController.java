package com.hospital.backend.controller.bloodbank;

import com.hospital.backend.model.bloodbank.BloodCollectionEvent;
import com.hospital.backend.service.bloodbank.BloodCollectionEventService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/blood-bank/collections")
@RequiredArgsConstructor
public class BloodCollectionEventController {
    private final BloodCollectionEventService collectionService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','BLOOD_BANK_TECH','TRANSFUSION_OFFICER')")
    public ResponseEntity<BloodCollectionEvent> record(@RequestBody BloodCollectionEvent event) {
        return ResponseEntity.ok(collectionService.recordCollection(event));
    }
}
