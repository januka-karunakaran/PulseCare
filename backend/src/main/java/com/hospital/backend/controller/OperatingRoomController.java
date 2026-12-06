package com.hospital.backend.controller;

import com.hospital.backend.dto.or.CreateOperatingRoomRequest;
import com.hospital.backend.enums.OperatingRoomStatus;
import com.hospital.backend.model.OperatingRoom;
import com.hospital.backend.service.OperatingRoomService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/or/rooms")
@RequiredArgsConstructor
public class OperatingRoomController {

    private final OperatingRoomService operatingRoomService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<OperatingRoom> createRoom(
            @Valid @RequestBody CreateOperatingRoomRequest request,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED).body(operatingRoomService.createRoom(request, actor));
    }

    @PatchMapping("/{roomId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<OperatingRoom> updateStatus(
            @PathVariable String roomId,
            @RequestParam OperatingRoomStatus status,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.ok(operatingRoomService.updateStatus(roomId, status, actor));
    }

    @GetMapping("/{roomId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE', 'STAFF')")
    public ResponseEntity<OperatingRoom> getRoom(@PathVariable String roomId) {
        return ResponseEntity.ok(operatingRoomService.getRoom(roomId));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE', 'STAFF')")
    public ResponseEntity<Page<OperatingRoom>> listRooms(
            @RequestParam(required = false) String siteId,
            @RequestParam(required = false) OperatingRoomStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageRequest pageable = PageRequest.of(page, Math.min(size, 100), Sort.by("roomCode").ascending());
        return ResponseEntity.ok(operatingRoomService.listRooms(siteId, status, pageable));
    }
}
