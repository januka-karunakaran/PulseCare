package com.hospital.backend.model.interop;

import com.hospital.backend.enums.interop.FhirValidationOutcome;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "interop_validation_results")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FhirValidationResult {

    @Id
    private String id;

    private String resourceType;

    private String profileVersion;

    private FhirValidationOutcome outcome;

    @Builder.Default
    private List<String> errors = new ArrayList<>();

    @Builder.Default
    private List<String> warnings = new ArrayList<>();

    private Instant validatedAt;
}
