package com.hospital.backend.controller.support;

import com.hospital.backend.model.support.HousekeepingTask;
import com.hospital.backend.service.support.HousekeepingService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/housekeeping/tasks")
@RequiredArgsConstructor
public class HousekeepingController {

    private final HousekeepingService service;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','HOUSEKEEPING_SUPERVISOR','NURSE')")
    public HousekeepingTask create(@RequestBody HousekeepingTask task) {
        return service.createTask(task);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','HOUSEKEEPING_SUPERVISOR','HOUSEKEEPING_STAFF')")
    public List<HousekeepingTask> list(@RequestParam(defaultValue = "DEFAULT") String facilityId) {
        return service.listByFacility(facilityId);
    }
}
