package com.hospital.backend.service.impl;

import com.hospital.backend.model.ImagingExposureMetadata;
import com.hospital.backend.repository.ImagingExposureMetadataRepository;
import com.hospital.backend.service.ImagingExposureService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class ImagingExposureServiceImpl implements ImagingExposureService {

    private final ImagingExposureMetadataRepository repository;

    @Override
    public ImagingExposureMetadata recordExposure(String orderId, BigDecimal doseValue, String doseUnit, String actorId) {
        if (doseValue == null || doseValue.compareTo(BigDecimal.ZERO) < 0 || doseUnit == null || doseUnit.isBlank()) {
            throw new IllegalArgumentException("Valid non-negative doseValue and doseUnit are required");
        }
        return repository.save(ImagingExposureMetadata.builder()
                .orderId(orderId)
                .doseValue(doseValue)
                .doseUnit(doseUnit)
                .dataSource("MANUAL_REPORTED_NOT_LIVE")
                .documentedBy(actorId)
                .documentedAt(Instant.now())
                .build());
    }
}
