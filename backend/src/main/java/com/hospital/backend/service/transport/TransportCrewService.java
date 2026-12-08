package com.hospital.backend.service.transport;

import com.hospital.backend.model.transport.TransportCrewMember;
import com.hospital.backend.repository.transport.TransportCrewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class TransportCrewService {
    private final TransportCrewRepository crewRepository;

    public TransportCrewMember registerCrew(TransportCrewMember crew) {
        crew.setCredentialStatus("NOT_VERIFIED");
        return crewRepository.save(crew);
    }

    public boolean isEligibleForDispatch(String staffId, Instant nowUtc) {
        return crewRepository.findByStaffId(staffId)
            .map(c -> "VERIFIED".equals(c.getCredentialStatus())
                && c.getLicenseExpiryUtc() != null && c.getLicenseExpiryUtc().isAfter(nowUtc))
            .orElse(false);
    }
}
