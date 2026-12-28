package com.hospital.backend.service.interop;

import com.hospital.backend.enums.interop.MpiMatchStatus;
import com.hospital.backend.model.Patient;
import com.hospital.backend.model.interop.MpiMatchCandidate;
import com.hospital.backend.repository.PatientRepository;
import com.hospital.backend.repository.interop.MpiMatchCandidateRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MpiDuplicateInvestigationServiceTest {

    @Mock private PatientRepository patientRepository;
    @Mock private MpiMatchCandidateRepository candidateRepository;
    @InjectMocks private MpiDuplicateInvestigationService service;

    @Test
    void scanPotentialDuplicates_flagsCandidateWithoutAutoMerging() {
        when(patientRepository.findAll()).thenReturn(List.of(
                Patient.builder().id("pat-1").fullName("Mala Silva").phone("0771234567").age(32).build(),
                Patient.builder().id("pat-2").fullName("Mala Silva").phone("0771234567").age(32).build()
        ));
        when(candidateRepository.save(any(MpiMatchCandidate.class))).thenAnswer(inv -> inv.getArgument(0));

        List<MpiMatchCandidate> dups = service.scanPotentialDuplicates();
        assertEquals(1, dups.size());
        assertFalse(dups.get(0).isAutoMergeAllowed());
        assertEquals(MpiMatchStatus.CANDIDATE, dups.get(0).getStatus());
    }
}
