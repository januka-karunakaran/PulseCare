package com.hospital.backend.ipc;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.hospital.backend.model.ipc.IpcSurveillanceCase;
import com.hospital.backend.service.ipc.IpcSurveillanceIndicatorsService;
import java.util.List;
import org.junit.jupiter.api.Test;

class IpcSurveillanceIndicatorsServiceTest {

    @Test
    void separatesConfirmedAndSuspectedAndLabelsMissingDenominator() {
        IpcSurveillanceIndicatorsService service = new IpcSurveillanceIndicatorsService();
        List<IpcSurveillanceCase> cases = List.of(
                IpcSurveillanceCase.builder().classification("CONFIRMED").build(),
                IpcSurveillanceCase.builder().classification("SUSPECTED").build());
        var res = service.summarize(cases, 0);
        assertEquals(1L, res.get("confirmedCount"));
        assertEquals(1L, res.get("suspectedCount"));
        assertEquals("INSUFFICIENT_DENOMINATOR", res.get("rateStatus"));
    }
}
