package com.hospital.backend.controller;

import com.hospital.backend.dto.ed.EdQueueItemDTO;
import com.hospital.backend.service.EdQueueService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ed/queues")
@RequiredArgsConstructor
public class EdQueueController {

    private final EdQueueService edQueueService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE', 'STAFF')")
    public ResponseEntity<Page<EdQueueItemDTO>> getQueue(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(edQueueService.getMinimalQueue(
                PageRequest.of(page, Math.min(size, 100), Sort.by("createdAt").ascending())));
    }
}
