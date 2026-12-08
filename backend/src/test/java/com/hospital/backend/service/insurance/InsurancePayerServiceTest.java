package com.hospital.backend.service.insurance;

import com.hospital.backend.model.insurance.InsurancePayer;
import com.hospital.backend.repository.insurance.InsurancePayerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InsurancePayerServiceTest {
    @Mock
    private InsurancePayerRepository payerRepository;

    @InjectMocks
    private InsurancePayerService service;

    @Test
    void enforcesNotConfiguredAndBlocksDuplicatePayer() {
        InsurancePayer existing = new InsurancePayer();
        existing.setPayerCode("PAY-1");
        when(payerRepository.findByPayerCode("PAY-1")).thenReturn(Optional.of(existing));
        assertThrows(IllegalStateException.class, () -> service.createPayer(existing));

        InsurancePayer fresh = new InsurancePayer();
        fresh.setPayerCode("PAY-2");
        fresh.setConnectivityMode("LIVE");
        when(payerRepository.findByPayerCode("PAY-2")).thenReturn(Optional.empty());
        when(payerRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        assertEquals("NOT_CONFIGURED", service.createPayer(fresh).getConnectivityMode());
    }
}
