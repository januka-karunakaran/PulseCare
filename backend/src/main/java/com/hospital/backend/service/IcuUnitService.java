package com.hospital.backend.service;

import com.hospital.backend.model.IcuUnit;

public interface IcuUnitService {
    IcuUnit createUnit(String siteId, String unitCode, String name, int capacity, boolean isolationCapable);
}
