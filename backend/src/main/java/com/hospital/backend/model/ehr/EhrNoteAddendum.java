package com.hospital.backend.model.ehr;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Document(collection = "ehr_note_addenda")
public class EhrNoteAddendum {
    @Id
    private String id;
    private String parentNoteNumber;
    private String addendumType;
    private String content;
    private String reason;
    private String authorId;
    private Instant createdAtUtc = Instant.now();
}
