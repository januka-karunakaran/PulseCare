package com.hospital.backend.portal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.portal.TelemedicineSafetyComplaint;
import com.hospital.backend.repository.portal.TelemedicineSafetyComplaintRepository;
import com.hospital.backend.service.portal.PatientPortalLinkingService;
import com.hospital.backend.service.portal.TelemedicineSafetyComplaintService;
import org.junit.jupiter.api.Test;

class TelemedicineSafetyComplaintServiceTest {

    @Test
    void opensComplaintForHumanStaffReview() {
        PatientPortalLinkingService linkingService = mock(PatientPortalLinkingService.class);
        TelemedicineSafetyComplaintRepository repo = mock(TelemedicineSafetyComplaintRepository.class);
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        TelemedicineSafetyComplaintService service = new TelemedicineSafetyComplaintService(linkingService, repo);

        TelemedicineSafetyComplaint saved = service.submitComplaint(
                "user-1", "pat-1", "fac-1", "apt-1", "AUDIO_QUALITY", "Call dropped twice");
        assertEquals("OPEN_FOR_STAFF_REVIEW", saved.getStatus());
    }
}
