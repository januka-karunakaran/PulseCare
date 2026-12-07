package com.hospital.backend.service.impl;

import com.hospital.backend.dto.icu.IcuFlowsheetWindowDTO;
import com.hospital.backend.model.IcuObservation;
import com.hospital.backend.repository.IcuObservationRepository;
import com.hospital.backend.service.IcuFlowsheetService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class IcuFlowsheetServiceImpl implements IcuFlowsheetService {

    private final IcuObservationRepository observationRepository;

    @Override
    public IcuFlowsheetWindowDTO getWindow(String encounterId) {
        List<IcuObservation> list = observationRepository.findByEncounterIdOrderByCollectedAtAsc(encounterId);
        return IcuFlowsheetWindowDTO.builder()
                .encounterId(encounterId)
                .dataStatus(list.isEmpty() ? "NO_OBSERVATIONS" : "COMPLETE")
                .observations(list)
                .build();
    }
}
