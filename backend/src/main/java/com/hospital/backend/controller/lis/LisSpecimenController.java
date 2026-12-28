package com.hospital.backend.controller.lis;

import com.hospital.backend.dto.lis.LisCollectSpecimenRequest;
import com.hospital.backend.model.LabSpecimen;
import com.hospital.backend.service.lis.LisAccessionService;
import com.hospital.backend.service.lis.LisBarcodeService;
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
    private final LisBarcodeService barcodeService;
    private final LisAccessionService accessionService;

    @PostMapping("/orders/{orderId}/collect")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_TECH')")
    public ResponseEntity<LabSpecimen> collectSpecimen(
            @PathVariable String orderId,
            @Valid @RequestBody LisCollectSpecimenRequest request
    ) {
        return new ResponseEntity<>(collectionService.collectSpecimen(orderId, request), HttpStatus.CREATED);
    }

    @PostMapping("/{specimenId}/barcode")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_TECH')")
    public ResponseEntity<LabSpecimen> assignBarcode(
            @PathVariable String specimenId,
            @RequestParam(required = false) String barcode
    ) {
        return ResponseEntity.ok(barcodeService.assignOrGenerateBarcode(specimenId, barcode));
    }

    @GetMapping("/barcode/{barcodeValue}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_TECH')")
    public ResponseEntity<LabSpecimen> lookupByBarcode(
            @PathVariable String barcodeValue,
            @RequestParam(required = false) String expectedPatientId
    ) {
        return ResponseEntity.ok(barcodeService.lookupByBarcode(barcodeValue, expectedPatientId));
    }

    @PostMapping("/{specimenId}/accession")
    @PreAuthorize("hasAnyRole('ADMIN', 'LAB_TECH')")
    public ResponseEntity<LabSpecimen> accessionSpecimen(
            @PathVariable String specimenId,
            @RequestParam(required = false) String accessionNumber
    ) {
        return ResponseEntity.ok(accessionService.accessionSpecimen(specimenId, accessionNumber));
    }
}
