package com.hospital.backend.service.interop;

import com.hospital.backend.enums.interop.MpiMatchStatus;
import com.hospital.backend.model.Patient;
import com.hospital.backend.model.interop.MpiMatchCandidate;
import com.hospital.backend.repository.PatientRepository;
import com.hospital.backend.repository.interop.MpiMatchCandidateRepository;
import com.hospital.backend.repository.interop.PatientExternalIdentifierRepository;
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
class MpiIdentityMatchingServiceTest {

    @Mock private PatientRepository patientRepository;
    @Mock private PatientExternalIdentifierRepository identifierRepository;
    @Mock private MpiMatchCandidateRepository candidateRepository;

    @InjectMocks
    private MpiIdentityMatchingService service;

    @Test
    void findCandidates_producesExplainableEvidenceAndNeverAutoMerges() {
        when(patientRepository.findAll()).thenReturn(List.of(
                Patient.builder().id("pat-1").fullName("Sunil Jayawardena").age(45).gender("MALE").build()));
        when(candidateRepository.save(any(MpiMatchCandidate.class))).thenAnswer(inv -> inv.getArgument(0));

        List<MpiMatchCandidate> candidates = service.findCandidates(
                null, null, "Sunil Jayawardena", null, "MALE", 45);

        assertEquals(1, candidates.size());
        MpiMatchCandidate c = candidates.get(0);
        assertFalse(c.isAutoMergeAllowed());
        assertEquals(MpiMatchStatus.CANDIDATE, c.getStatus());
        assertTrue(c.getMatchingEvidence().contains("EXACT_FULL_NAME"));
        assertTrue(c.getMatchingEvidence().contains("EXACT_AGE"));
    }
}
