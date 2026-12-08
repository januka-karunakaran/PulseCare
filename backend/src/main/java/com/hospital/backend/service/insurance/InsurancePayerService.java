package com.hospital.backend.service.insurance;

import com.hospital.backend.model.insurance.InsurancePayer;
import com.hospital.backend.repository.insurance.InsurancePayerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InsurancePayerService {
    private final InsurancePayerRepository payerRepository;

    public InsurancePayer createPayer(InsurancePayer payer) {
        if (payerRepository.findByPayerCode(payer.getPayerCode()).isPresent()) {
            throw new IllegalStateException("Duplicate payer code: " + payer.getPayerCode());
        }
        payer.setConnectivityMode("NOT_CONFIGURED");
        return payerRepository.save(payer);
    }

    public List<InsurancePayer> listAll() {
        return payerRepository.findAll();
    }
}
