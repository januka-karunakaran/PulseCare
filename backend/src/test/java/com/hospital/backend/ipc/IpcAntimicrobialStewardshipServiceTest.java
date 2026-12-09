package com.hospital.backend.ipc;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.ipc.IpcAntimicrobialStewardshipReview;
import com.hospital.backend.repository.ipc.IpcAntimicrobialStewardshipReviewRepository;
import com.hospital.backend.service.ipc.IpcAntimicrobialStewardshipService;
import org.junit.jupiter.api.Test;

class IpcAntimicrobialStewardshipServiceTest {

    @Test
    void requiresHumanReviewerAndNeverAutoModifiesPrescriptions() {
        IpcAntimicrobialStewardshipReviewRepository repo = mock(IpcAntimicrobialStewardshipReviewRepository.class);
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        IpcAntimicrobialStewardshipService service = new IpcAntimicrobialStewardshipService(repo);

        IpcAntimicrobialStewardshipReview noReviewer = IpcAntimicrobialStewardshipReview.builder().build();
        assertThrows(SecurityException.class, () -> service.recordReview(noReviewer));

        noReviewer.setReviewerClinicianId("pharm-1");
        assertFalse(service.recordReview(noReviewer).isAutoPrescriptionModified());
    }
}
