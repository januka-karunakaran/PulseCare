package com.hospital.backend.service.hr;

import com.hospital.backend.model.hr.EmployeeMaster;
import com.hospital.backend.repository.hr.EmployeeMasterRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmployeeMasterService {

    private final EmployeeMasterRepository repository;

    public EmployeeMaster createEmployee(EmployeeMaster employee) {
        repository.findByEmployeeNumber(employee.getEmployeeNumber()).ifPresent(e -> {
            throw new IllegalStateException("Duplicate employeeNumber: " + employee.getEmployeeNumber());
        });
        repository.findByUserIdAndFacilityId(employee.getUserId(), employee.getFacilityId()).ifPresent(e -> {
            throw new IllegalStateException("User already linked to an employee in facility");
        });
        return repository.save(employee);
    }

    public List<EmployeeMaster> listByFacility(String facilityId) {
        return repository.findByFacilityId(facilityId);
    }
}
