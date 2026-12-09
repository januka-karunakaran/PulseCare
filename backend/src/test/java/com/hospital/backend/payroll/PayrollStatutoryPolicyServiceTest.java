package com.hospital.backend.payroll;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.payroll.PayrollStatutoryPolicy;
import com.hospital.backend.repository.payroll.PayrollStatutoryPolicyRepository;
import com.hospital.backend.service.payroll.PayrollStatutoryPolicyService;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class PayrollStatutoryPolicyServiceTest {

    @Test
    void blocksWhenStatutoryPolicyNotConfigured() {
        PayrollStatutoryPolicyRepository repo = mock(PayrollStatutoryPolicyRepository.class);
        PayrollStatutoryPolicyService service = new PayrollStatutoryPolicyService(repo);

        when(repo.findByFacilityIdAndStatus("fac-1", "VERIFIED_APPROVED")).thenReturn(Optional.empty());
        assertThrows(IllegalStateException.class, () -> service.requireVerifiedPolicy("fac-1"));

        PayrollStatutoryPolicy synthetic = PayrollStatutoryPolicy.builder()
                .facilityId("fac-1")
                .epfEmployeeRate(new BigDecimal("0.08"))
                .epfEmployerRate(new BigDecimal("0.12"))
                .etfEmployerRate(new BigDecimal("0.03"))
                .status("VERIFIED_APPROVED")
                .build();
        when(repo.findByFacilityIdAndStatus("fac-1", "VERIFIED_APPROVED")).thenReturn(Optional.of(synthetic));
        assertEquals(new BigDecimal("0.08"), service.requireVerifiedPolicy("fac-1").getEpfEmployeeRate());
    }
}
