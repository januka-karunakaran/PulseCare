package com.hospital.backend.hr;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

import com.hospital.backend.model.hr.EmployeeGrade;
import com.hospital.backend.repository.hr.EmployeeGradeRepository;
import com.hospital.backend.service.hr.EmployeeGradeService;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class EmployeeGradeServiceTest {

    @Test
    void rejectsInvertedSalaryRange() {
        EmployeeGradeService service = new EmployeeGradeService(mock(EmployeeGradeRepository.class));
        EmployeeGrade invalid = EmployeeGrade.builder()
                .gradeCode("G1")
                .minSalaryLkr(new BigDecimal("200000.00"))
                .maxSalaryLkr(new BigDecimal("100000.00"))
                .build();
        assertThrows(IllegalArgumentException.class, () -> service.saveGrade(invalid));
    }
}
