package com.hospital.backend.controller.lis;

import com.hospital.backend.dto.lis.LisCollectSpecimenRequest;
import com.hospital.backend.model.LabSpecimen;
import com.hospital.backend.service.lis.LisSpecimenCollectionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/lis/specimens")
@RequiredArgsConstructor
public class LisSpecimenController {

    private final LisSpecimenCollectionService collectionService;

    @PostMapping("/orders/{orderId}/collect")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_TECH')")
    public ResponseEntity<LabSpecimen> collectSpecimen(
            @PathVariable String orderId,
            @Valid @RequestBody LisCollectSpecimenRequest request
    ) {
        return new ResponseEntity<>(collectionService.collectSpecimen(orderId, request), HttpStatus.CREATED);
    }
}
