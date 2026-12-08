package com.hospital.backend.service.insurance;

import com.hospital.backend.model.insurance.PayerContractTariff;
import com.hospital.backend.repository.insurance.PayerContractTariffRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PayerContractTariffServiceTest {
    @Mock
    private PayerContractTariffRepository tariffRepository;

    @InjectMocks
    private PayerContractTariffService service;

    @Test
    void blocksMutationOfFrozenTariff() {
        PayerContractTariff frozen = new PayerContractTariff();
        frozen.setContractCode("TRF-1");
        frozen.setFrozen(true);
        when(tariffRepository.findByContractCode("TRF-1")).thenReturn(Optional.of(frozen));

        PayerContractTariff update = new PayerContractTariff();
        update.setContractCode("TRF-1");
        assertThrows(IllegalStateException.class, () -> service.saveTariff(update));
    }
}
