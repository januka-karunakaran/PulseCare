package com.hospital.backend.repository.ehr;

import com.hospital.backend.model.ehr.EhrNoteAddendum;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface EhrNoteAddendumRepository extends MongoRepository<EhrNoteAddendum, String> {
    List<EhrNoteAddendum> findByParentNoteNumber(String parentNoteNumber);
}
