package com.hospital.backend.controller.lis;

import com.hospital.backend.dto.lis.LisCollectSpecimenRequest;
import com.hospital.backend.dto.lis.LisRejectSpecimenRequest;
import com.hospital.backend.enums.SpecimenStatus;
import com.hospital.backend.model.LabSpecimen;
import com.hospital.backend.model.lis.LabSpecimenEvent;
import com.hospital.backend.model.lis.SpecimenRecollectionRequest;
import com.hospital.backend.service.lis.LisAccessionService;
import com.hospital.backend.service.lis.LisBarcodeService;
import com.hospital.backend.service.lis.LisRecollectionService;
import com.hospital.backend.service.lis.LisSpecimenCollectionService;
import com.hospital.backend.service.lis.LisSpecimenLifecycleService;
import com.hospital.backend.service.lis.LisSpecimenRejectionService;
import com.hospital.backend.service.lis.LisSpecimenTrackingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lis/specimens")
@RequiredArgsConstructor
public class LisSpecimenController {

    private final LisSpecimenCollectionService collectionService;
    private final LisBarcodeService barcodeService;
    private final LisAccessionService accessionService;
    private final LisSpecimenLifecycleService lifecycleService;
    private final LisSpecimenTrackingService trackingService;
    private final LisSpecimenRejectionService rejectionService;
    private final LisRecollectionService recollectionService;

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

    @PostMapping("/{specimenId}/transition")
    @PreAuthorize("hasAnyRole('ADMIN', 'LAB_TECH')")
    public ResponseEntity<LabSpecimen> transitionSpecimen(
            @PathVariable String specimenId,
            @RequestParam SpecimenStatus targetStatus,
            @RequestParam(required = false) String notes
    ) {
        return ResponseEntity.ok(lifecycleService.transitionStatus(specimenId, targetStatus, notes));
    }

    @GetMapping("/{specimenId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_TECH', 'PATIENT')")
    public ResponseEntity<LabSpecimen> getSpecimen(@PathVariable String specimenId) {
        return ResponseEntity.ok(trackingService.getSpecimen(specimenId));
    }

    @GetMapping("/{specimenId}/events")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_TECH', 'PATIENT')")
    public ResponseEntity<List<LabSpecimenEvent>> getSpecimenEvents(@PathVariable String specimenId) {
        return ResponseEntity.ok(trackingService.getEvents(specimenId));
    }

    @GetMapping("/orders/{orderId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_TECH', 'PATIENT')")
    public ResponseEntity<List<LabSpecimen>> getSpecimensByOrder(@PathVariable String orderId) {
        return ResponseEntity.ok(trackingService.getByOrder(orderId));
    }

    @GetMapping("/patients/{patientId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_TECH', 'PATIENT')")
    public ResponseEntity<List<LabSpecimen>> getSpecimensByPatient(@PathVariable String patientId) {
        return ResponseEntity.ok(trackingService.getByPatient(patientId));
    }

    @PostMapping("/{specimenId}/reject")
    @PreAuthorize("hasAnyRole('ADMIN', 'LAB_TECH')")
    public ResponseEntity<LabSpecimen> rejectSpecimen(
            @PathVariable String specimenId,
            @Valid @RequestBody LisRejectSpecimenRequest request
    ) {
        return ResponseEntity.ok(rejectionService.rejectSpecimen(specimenId, request));
    }

    @PostMapping("/{specimenId}/recollection-request")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_TECH')")
    public ResponseEntity<SpecimenRecollectionRequest> requestRecollection(
            @PathVariable String specimenId,
            @RequestParam(required = false) String notes
    ) {
        return new ResponseEntity<>(recollectionService.requestRecollection(specimenId, notes), HttpStatus.CREATED);
    }

    @PostMapping("/recollections/{requestId}/collect")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_TECH')")
    public ResponseEntity<LabSpecimen> completeRecollection(
            @PathVariable String requestId,
            @Valid @RequestBody LisCollectSpecimenRequest request
    ) {
        return new ResponseEntity<>(recollectionService.completeRecollection(requestId, request), HttpStatus.CREATED);
    }
}
