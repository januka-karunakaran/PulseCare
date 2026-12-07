package com.hospital.backend.service;

import com.hospital.backend.model.ImagingContrastEvent;

public interface ImagingContrastService {
    ImagingContrastEvent recordContrast(String orderId, String agent, String volumeMl, boolean allergyAndConsentVerified, String actorId);
}
