package com.hospital.backend.controller.ipc;

import com.hospital.backend.model.ipc.IpcSurveillanceCase;
import com.hospital.backend.service.ipc.IpcSurveillanceService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ipc/surveillance")
@RequiredArgsConstructor
public class IpcSurveillanceController {

    private final IpcSurveillanceService service;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','IPC_OFFICER','DOCTOR','NURSE')")
    public List<IpcSurveillanceCase> list(@RequestParam(defaultValue = "DEFAULT") String facilityId) {
        return service.listByFacility(facilityId);
    }

    @PostMapping("/{caseId}/confirm")
    @PreAuthorize("hasAnyRole('ADMIN','IPC_OFFICER','DOCTOR')")
    public IpcSurveillanceCase confirm(@PathVariable String caseId, Authentication auth) {
        return service.confirmCase(caseId, auth.getName());
    }
}
