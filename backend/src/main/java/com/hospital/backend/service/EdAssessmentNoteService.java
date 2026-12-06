package com.hospital.backend.service;

import com.hospital.backend.model.EdAssessmentNote;

public interface EdAssessmentNoteService {
    EdAssessmentNote createAndSignNote(String visitId, String clinicalText, String authorId);
    EdAssessmentNote updateNote(String noteId, String newText, String actorId);
}
