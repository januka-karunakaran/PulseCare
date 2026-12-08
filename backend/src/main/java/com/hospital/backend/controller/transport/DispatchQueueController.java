package com.hospital.backend.controller.transport;

import com.hospital.backend.model.transport.TransportRequest;
import com.hospital.backend.service.transport.DispatchQueueService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/transport/dispatch")
@RequiredArgsConstructor
public class DispatchQueueController {
    private final DispatchQueueService queueService;

    @GetMapping("/queue")
    @PreAuthorize("hasAnyRole('DISPATCHER','ADMIN')")
    public ResponseEntity<List<TransportRequest>> getQueue() {
        return ResponseEntity.ok(queueService.getPendingQueue());
    }
}
