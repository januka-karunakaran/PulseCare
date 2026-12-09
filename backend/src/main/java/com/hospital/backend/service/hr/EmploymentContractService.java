package com.hospital.backend.service.hr;

import com.hospital.backend.model.hr.EmploymentContract;
import com.hospital.backend.repository.hr.EmploymentContractRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmploymentContractService {

    private final EmploymentContractRepository repository;

    public EmploymentContract createContract(EmploymentContract contract) {
        if (contract.getEndDate() != null && contract.getEndDate().isBefore(contract.getStartDate())) {
            throw new IllegalArgumentException("Contract endDate cannot be before startDate");
        }
        if ("ACTIVE".equals(contract.getStatus())
                && !repository.findByEmployeeIdAndStatus(contract.getEmployeeId(), "ACTIVE").isEmpty()) {
            throw new IllegalStateException("Employee already has an ACTIVE contract");
        }
        return repository.save(contract);
    }
}
