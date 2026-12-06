package com.hospital.backend.controller;

import com.hospital.backend.dto.or.ScheduleOrRequest;
import com.hospital.backend.model.OrScheduleBooking;
import com.hospital.backend.service.OrSchedulingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/or/schedule")
@RequiredArgsConstructor
public class OrSchedulingController {

    private final OrSchedulingService orSchedulingService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<OrScheduleBooking> bookRoom(
            @Valid @RequestBody ScheduleOrRequest request,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED).body(orSchedulingService.bookRoom(request, actor));
    }

    @PostMapping("/{bookingId}/reschedule")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<OrScheduleBooking> reschedule(
            @PathVariable String bookingId,
            @Valid @RequestBody ScheduleOrRequest request,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.ok(orSchedulingService.reschedule(bookingId, request, actor));
    }

    @PostMapping("/{bookingId}/cancel")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<OrScheduleBooking> cancelBooking(
            @PathVariable String bookingId,
            @RequestParam String reason,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.ok(orSchedulingService.cancelBooking(bookingId, reason, actor));
    }
}
