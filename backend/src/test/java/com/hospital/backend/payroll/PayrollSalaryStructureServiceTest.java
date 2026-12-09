package com.hospital.backend.payroll;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.payroll.PayrollSalaryStructure;
import com.hospital.backend.repository.payroll.PayrollSalaryStructureRepository;
import com.hospital.backend.service.payroll.PayrollSalaryStructureService;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class PayrollSalaryStructureServiceTest {

    @Test
    void enforcesBigDecimalScaleAndNonNegativeBasic() {
        PayrollSalaryStructureRepository repo = mock(PayrollSalaryStructureRepository.class);
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        PayrollSalaryStructureService service = new PayrollSalaryStructureService(repo);

        PayrollSalaryStructure neg = PayrollSalaryStructure.builder().basicSalary(new BigDecimal("-1")).build();
        assertThrows(IllegalArgumentException.class, () -> service.saveStructure(neg));

        PayrollSalaryStructure valid = PayrollSalaryStructure.builder().basicSalary(new BigDecimal("100000")).build();
        PayrollSalaryStructure saved = service.saveStructure(valid);
        assertEquals(new BigDecimal("100000.00"), saved.getBasicSalary());
        assertEquals("LKR", saved.getCurrency());
    }
}
