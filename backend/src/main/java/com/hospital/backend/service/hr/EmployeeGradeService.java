package com.hospital.backend.service.hr;

import com.hospital.backend.model.hr.EmployeeGrade;
import com.hospital.backend.repository.hr.EmployeeGradeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmployeeGradeService {

    private final EmployeeGradeRepository repository;

    public EmployeeGrade saveGrade(EmployeeGrade grade) {
        if (grade.getMinSalaryLkr() == null || grade.getMaxSalaryLkr() == null
                || grade.getMinSalaryLkr().compareTo(grade.getMaxSalaryLkr()) > 0) {
            throw new IllegalArgumentException("Invalid salary range for grade");
        }
        return repository.save(grade);
    }
}
