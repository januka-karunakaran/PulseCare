package com.hospital.backend.service;

import com.hospital.backend.model.EdBay;

public interface EdBayService {
    EdBay createBay(String siteId, String zoneCode, String bayCode);
    boolean isBayAvailable(String bayId);
}
