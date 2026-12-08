package com.hospital.backend.service.insurance;

import org.springframework.stereotype.Service;

@Service
public class DisabledPayerInteroperabilityAdapter implements PayerInteroperabilityAdapter {
    @Override
    public String getAdapterStatus() {
        return "NOT_CONFIGURED";
    }
}
