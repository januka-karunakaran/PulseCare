package com.hospital.backend.service.ehr;

import com.hospital.backend.model.ehr.EhrClinicalNote;
import com.hospital.backend.repository.ehr.EhrClinicalNoteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EhrPatientReleaseService {
    private final EhrClinicalNoteRepository noteRepository;

    public List<EhrClinicalNote> getReleasedNotesForPatient(String patientId, String callerPatientId) {
        if (!patientId.equals(callerPatientId)) {
            throw new SecurityException("Cross-patient portal access denied");
        }
        return noteRepository.findByPatientId(patientId).stream()
            .filter(n -> "SIGNED".equals(n.getStatus()))
            .toList();
    }
}
