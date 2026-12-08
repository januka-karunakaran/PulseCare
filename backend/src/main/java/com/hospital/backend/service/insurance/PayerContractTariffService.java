package com.hospital.backend.service.insurance;

import com.hospital.backend.model.insurance.PayerContractTariff;
import com.hospital.backend.repository.insurance.PayerContractTariffRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PayerContractTariffService {
    private final PayerContractTariffRepository tariffRepository;

    public PayerContractTariff saveTariff(PayerContractTariff tariff) {
        tariffRepository.findByContractCode(tariff.getContractCode()).ifPresent(existing -> {
            if (existing.isFrozen()) {
                throw new IllegalStateException("Cannot mutate frozen contract tariff: " + tariff.getContractCode());
            }
        });
        return tariffRepository.save(tariff);
    }
}
