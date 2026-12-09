package com.hospital.backend.portal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.portal.PortalWaitlistOffer;
import com.hospital.backend.repository.portal.PortalWaitlistOfferRepository;
import com.hospital.backend.service.portal.PortalWaitlistOfferService;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class PortalWaitlistOfferServiceTest {

    @Test
    void rejectsExpiredOrAlreadyClaimedWaitlistOffer() {
        PortalWaitlistOfferRepository repo = mock(PortalWaitlistOfferRepository.class);
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        PortalWaitlistOfferService service = new PortalWaitlistOfferService(repo);
        Instant now = Instant.now();

        PortalWaitlistOffer offer = PortalWaitlistOffer.builder()
                .id("off-1")
                .patientId("pat-1")
                .slotId("slot-1")
                .waitlistConsentGiven(true)
                .status("OFFERED")
                .expiresAt(now.plusSeconds(300))
                .build();

        when(repo.findById("off-1")).thenReturn(Optional.of(offer));
        assertEquals("ACCEPTED", service.acceptOffer("pat-1", "off-1", now).getStatus());
        assertThrows(IllegalStateException.class, () -> service.acceptOffer("pat-1", "off-1", now));
    }
}
