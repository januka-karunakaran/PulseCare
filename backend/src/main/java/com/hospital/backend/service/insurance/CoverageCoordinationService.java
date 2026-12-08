package com.hospital.backend.service.insurance;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CoverageCoordinationService {

    public void validatePriorityOrder(List<String> priorities) {
        long primaryCount = priorities.stream().filter("PRIMARY"::equals).count();
        if (primaryCount > 1) {
            throw new IllegalStateException("Multiple PRIMARY coverages require manual coordination-of-benefits review");
        }
    }
}
