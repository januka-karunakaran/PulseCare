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
@Document(collection = "performed_imaging_exams")
public class PerformedImagingExam {
    @Id
    private String id;
    @Indexed(unique = true)
    private String orderId;
    private String technologistId;
    private String status; // ARRIVED, IN_PROGRESS, PERFORMED, NO_SHOW
    private String procedureNotes;
    private Instant performedAt;
}
