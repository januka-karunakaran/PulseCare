package com.hospital.backend.service;

import com.hospital.backend.model.IcuBed;

public interface IcuBedService {
    IcuBed registerBed(String siteId, String unitCode, String bedCode, boolean ventilatorReady, boolean isolationBed);
    boolean isBedAvailable(String bedId);
}
