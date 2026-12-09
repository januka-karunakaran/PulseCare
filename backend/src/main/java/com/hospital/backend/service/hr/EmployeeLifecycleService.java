package com.hospital.backend.service.hr;

import com.hospital.backend.model.hr.EmployeeMaster;
import com.hospital.backend.repository.hr.EmployeeMasterRepository;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmployeeLifecycleService {

    private static final Map<String, Set<String>> ALLOWED_TRANSITIONS = Map.of(
            "ONBOARDING", Set.of("ACTIVE", "PROBATION", "TERMINATED"),
            "PROBATION", Set.of("CONFIRMED", "SUSPENDED", "RESIGNED", "TERMINATED"),
            "ACTIVE", Set.of("CONFIRMED", "SUSPENDED", "RESIGNED", "TERMINATED"),
            "CONFIRMED", Set.of("SUSPENDED", "RESIGNED", "TERMINATED"),
            "SUSPENDED", Set.of("ACTIVE", "CONFIRMED", "TERMINATED"),
            "RESIGNED", Set.of("ARCHIVED"),
            "TERMINATED", Set.of("ARCHIVED")
    );

    private final EmployeeMasterRepository repository;

    public EmployeeMaster transitionStatus(String employeeId, String nextStatus) {
        EmployeeMaster employee = repository.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found"));
        Set<String> allowed = ALLOWED_TRANSITIONS.getOrDefault(employee.getStatus(), Set.of());
        if (!allowed.contains(nextStatus)) {
            throw new IllegalStateException(
                    "Invalid lifecycle transition from " + employee.getStatus() + " to " + nextStatus);
        }
        employee.setStatus(nextStatus);
        return repository.save(employee);
    }
}
