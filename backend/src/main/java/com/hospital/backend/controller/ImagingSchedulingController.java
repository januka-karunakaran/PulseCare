package com.hospital.backend.controller;

import com.hospital.backend.model.ImagingScheduleBooking;
import com.hospital.backend.service.ImagingSchedulingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestController
@RequestMapping("/api/radiology/schedule")
@RequiredArgsConstructor
public class ImagingSchedulingController {

    private final ImagingSchedulingService schedulingService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'STAFF')")
    public ResponseEntity<ImagingScheduleBooking> book(
            @RequestParam String siteId,
            @RequestParam String modalityId,
            @RequestParam String orderId,
            @RequestParam Instant startAt,
            @RequestParam Instant endAt,
            @RequestParam(required = false) String idempotencyKey,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(schedulingService.bookSlot(siteId, modalityId, orderId, startAt, endAt, idempotencyKey, actor));
    }
}
