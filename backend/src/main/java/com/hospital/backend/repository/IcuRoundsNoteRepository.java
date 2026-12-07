package com.hospital.backend.repository;

import com.hospital.backend.model.IcuRoundsNote;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface IcuRoundsNoteRepository extends MongoRepository<IcuRoundsNote, String> {
}
