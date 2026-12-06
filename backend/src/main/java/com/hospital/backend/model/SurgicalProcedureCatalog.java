package com.hospital.backend.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "surgical_procedures")
public class SurgicalProcedureCatalog {
    @Id
    private String id;

    @Indexed(unique = true)
    private String procedureCode;

    private String name;
    private String specialty;
    private boolean active;
    private String updatedBy;

    @LastModifiedDate
    private Instant updatedAt;
}
