package com.hospital.backend.repository.portal;

import com.hospital.backend.model.portal.PortalWaitlistOffer;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PortalWaitlistOfferRepository extends MongoRepository<PortalWaitlistOffer, String> {
}
