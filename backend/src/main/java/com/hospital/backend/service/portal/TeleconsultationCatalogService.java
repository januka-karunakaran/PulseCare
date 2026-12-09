package com.hospital.backend.service.portal;

import com.hospital.backend.model.portal.TeleconsultationServiceCatalogItem;
import com.hospital.backend.repository.portal.TeleconsultationServiceCatalogRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TeleconsultationCatalogService {

    private final TeleconsultationServiceCatalogRepository catalogRepository;

    public List<TeleconsultationServiceCatalogItem> listActiveServices() {
        return catalogRepository.findByActiveTrue();
    }
}
