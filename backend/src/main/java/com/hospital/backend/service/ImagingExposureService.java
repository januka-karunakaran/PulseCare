package com.hospital.backend.service;

import com.hospital.backend.model.ImagingExposureMetadata;

import java.math.BigDecimal;

public interface ImagingExposureService {
    ImagingExposureMetadata recordExposure(String orderId, BigDecimal doseValue, String doseUnit, String actorId);
}
