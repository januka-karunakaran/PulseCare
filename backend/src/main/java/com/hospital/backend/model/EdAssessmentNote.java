package com.hospital.backend.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "ed_assessment_notes")
public class EdAssessmentNote {
    @Id
    private String id;
    @Indexed
    private String visitId;
    private String authorId;
    private String clinicalText;
    private boolean finalized;
    private Instant signedAt;
    private String addendumOfNoteId;
}
