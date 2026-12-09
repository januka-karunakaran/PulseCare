package com.hospital.backend.service.ipc;

import com.hospital.backend.model.ipc.IpcSurveillanceCase;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class IpcSurveillanceIndicatorsService {

    public Map<String, Object> summarize(List<IpcSurveillanceCase> cases, int patientDaysDenominator) {
        long confirmed = cases.stream().filter(c -> "CONFIRMED".equals(c.getClassification())).count();
        long suspected = cases.stream().filter(c -> "SUSPECTED".equals(c.getClassification())).count();
        return Map.of(
                "confirmedCount", confirmed,
                "suspectedCount", suspected,
                "patientDaysDenominator", patientDaysDenominator,
                "rateStatus", patientDaysDenominator <= 0 ? "INSUFFICIENT_DENOMINATOR" : "COMPUTABLE"
        );
    }
}
