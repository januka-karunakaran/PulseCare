package com.hospital.backend.dto.interop;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParsedHl7Message {
    private boolean valid;
    private String sendingApplication;
    private String sendingFacility;
    private String messageType;
    private String messageControlId;
    private String hl7Version;
    private String patientIdentifier;
    @Builder.Default
    private List<String> segments = new ArrayList<>();
    @Builder.Default
    private List<String> errors = new ArrayList<>();
}
