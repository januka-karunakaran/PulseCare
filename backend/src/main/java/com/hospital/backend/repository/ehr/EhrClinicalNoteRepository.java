package com.hospital.backend.repository.ehr;

import com.hospital.backend.model.ehr.EhrClinicalNote;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface EhrClinicalNoteRepository extends MongoRepository<EhrClinicalNote, String> {
    Optional<EhrClinicalNote> findByNoteNumber(String noteNumber);
    List<EhrClinicalNote> findByPatientId(String patientId);
}
