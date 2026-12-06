package com.hospital.backend.service.impl;

import com.hospital.backend.model.SurgicalImplantRecord;
import com.hospital.backend.repository.SurgicalImplantRepository;
import com.hospital.backend.service.SurgicalImplantService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class SurgicalImplantServiceImpl implements SurgicalImplantService {

    private final SurgicalImplantRepository repository;

    @Override
    public SurgicalImplantRecord recordImplant(String caseId, String patientId, String udiOrSerial, String lotNumber,
                                               String manufacturer, boolean recalled, BigDecimal unitCost, String actorId) {
        if (recalled) {
            throw new IllegalStateException("Recalled implant device cannot be implanted: " + udiOrSerial);
        }
        if (repository.findByUdiOrSerialNumber(udiOrSerial).isPresent()) {
            throw new IllegalStateException("Duplicate implant UDI/serial number: " + udiOrSerial);
        }
        SurgicalImplantRecord rec = SurgicalImplantRecord.builder()
                .caseId(caseId)
                .patientId(patientId)
                .udiOrSerialNumber(udiOrSerial)
                .lotNumber(lotNumber)
                .manufacturer(manufacturer)
                .recalled(false)
                .unitCostSnapshot(unitCost)
                .implantedBy(actorId)
                .implantedAt(Instant.now())
                .build();
        return repository.save(rec);
    }
}
