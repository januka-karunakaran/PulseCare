package com.hospital.backend.service.impl;

import com.hospital.backend.model.IcuRoundsNote;
import com.hospital.backend.repository.IcuRoundsNoteRepository;
import com.hospital.backend.service.IcuRoundsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class IcuRoundsServiceImpl implements IcuRoundsService {

    private final IcuRoundsNoteRepository repository;

    @Override
    public IcuRoundsNote signRoundsNote(String encounterId, String dailyGoals, String clinicianId) {
        return repository.save(IcuRoundsNote.builder()
                .encounterId(encounterId)
                .dailyGoals(dailyGoals)
                .signed(true)
                .signedBy(clinicianId)
                .signedAt(Instant.now())
                .build());
    }
}
