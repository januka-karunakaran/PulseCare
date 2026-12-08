package com.hospital.backend.service.insurance;

import org.springframework.stereotype.Service;

@Service
public class ArAgingService {

    public String classifyBucket(long daysPastDue) {
        if (daysPastDue <= 30) return "0-30";
        if (daysPastDue <= 60) return "31-60";
        if (daysPastDue <= 90) return "61-90";
        return "90+";
    }
}
