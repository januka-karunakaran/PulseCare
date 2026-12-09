package com.hospital.backend.quality;

import static org.junit.jupiter.api.Assertions.assertFalse;

import com.hospital.backend.service.quality.QualityComplaintBridgeService;
import org.junit.jupiter.api.Test;

class QualityComplaintBridgeServiceTest {

    @Test
    void separatesPatientVisibleResponseFromInternalNotes() {
        QualityComplaintBridgeService service = new QualityComplaintBridgeService();
        var view = service.buildPatientSafeView("cmp-1", "We are reviewing your feedback.", "Internal RCA note");
        assertFalse(view.values().stream().anyMatch(v -> v.contains("Internal RCA note")));
    }
}
