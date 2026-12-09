package com.hospital.backend.repository.portal;

import com.hospital.backend.model.portal.TeleconsultationServiceCatalogItem;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface TeleconsultationServiceCatalogRepository extends MongoRepository<TeleconsultationServiceCatalogItem, String> {
    List<TeleconsultationServiceCatalogItem> findByActiveTrue();
}
