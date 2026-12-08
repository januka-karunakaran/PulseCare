package com.hospital.backend.controller.transport;

import com.hospital.backend.model.transport.TransportRequest;
import com.hospital.backend.service.transport.TransportRequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transport/requests")
@RequiredArgsConstructor
public class TransportRequestController {
    private final TransportRequestService requestService;

    @PostMapping
    @PreAuthorize("hasAnyRole('DOCTOR','NURSE','DISPATCHER','ADMIN')")
    public ResponseEntity<TransportRequest> submit(@RequestBody TransportRequest req) {
        return ResponseEntity.ok(requestService.submit(req));
    }

    @GetMapping("/patient/{patientId}")
    @PreAuthorize("hasAnyRole('DOCTOR','NURSE','DISPATCHER','ADMIN')")
    public ResponseEntity<List<TransportRequest>> listByPatient(@PathVariable String patientId) {
        return ResponseEntity.ok(requestService.getForPatient(patientId, null, true));
    }
}
