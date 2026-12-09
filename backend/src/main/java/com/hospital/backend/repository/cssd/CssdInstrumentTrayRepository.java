package com.hospital.backend.repository.cssd;

import com.hospital.backend.model.cssd.CssdInstrumentTray;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface CssdInstrumentTrayRepository extends MongoRepository<CssdInstrumentTray, String> {
    Optional<CssdInstrumentTray> findByTrayCode(String trayCode);
    List<CssdInstrumentTray> findByFacilityId(String facilityId);
}
