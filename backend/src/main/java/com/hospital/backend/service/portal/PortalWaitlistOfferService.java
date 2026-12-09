package com.hospital.backend.service.portal;

import com.hospital.backend.model.portal.PortalWaitlistOffer;
import com.hospital.backend.repository.portal.PortalWaitlistOfferRepository;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PortalWaitlistOfferService {

    private final PortalWaitlistOfferRepository offerRepository;

    public PortalWaitlistOffer acceptOffer(String patientId, String offerId, Instant now) {
        PortalWaitlistOffer offer = offerRepository.findById(offerId)
                .orElseThrow(() -> new IllegalArgumentException("Waitlist offer not found"));
        if (!offer.getPatientId().equals(patientId)) {
            throw new SecurityException("Cannot accept another patient's waitlist offer");
        }
        if (!offer.isWaitlistConsentGiven()) {
            throw new SecurityException("Waitlist consent not recorded");
        }
        if (!"OFFERED".equals(offer.getStatus())) {
            throw new IllegalStateException("Offer is no longer available");
        }
        if (offer.getExpiresAt() != null && offer.getExpiresAt().isBefore(now)) {
            offer.setStatus("EXPIRED");
            offerRepository.save(offer);
            throw new IllegalStateException("Waitlist offer expired");
        }
        offer.setStatus("ACCEPTED");
        return offerRepository.save(offer);
    }
}
