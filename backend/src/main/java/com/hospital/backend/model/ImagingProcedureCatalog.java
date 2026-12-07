package com.hospital.backend.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "imaging_procedures")
public class ImagingProcedureCatalog {
    @Id
    private String id;
    @Indexed(unique = true)
    private String examCode;
    private String label;
    private String modalityType;
    private int defaultDurationMinutes;
    private boolean contrastRequiredReference;
    private String billingCodeReference;
    private boolean active;
}
