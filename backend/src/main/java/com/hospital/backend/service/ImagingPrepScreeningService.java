package com.hospital.backend.service;

import com.hospital.backend.model.ImagingPrepScreening;

public interface ImagingPrepScreeningService {
    ImagingPrepScreening recordScreening(String orderId, boolean pregnancyScreened, boolean implantScreened,
                                         boolean contrastAllergyScreened, String consentDocRef, String actorId);
}
