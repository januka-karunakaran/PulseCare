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
public class BundleProcessingReport {
    private boolean valid;
    private String bundleType;
    private int totalEntries;
    @Builder.Default
    private List<String> processingOrder = new ArrayList<>();
    @Builder.Default
    private List<String> errors = new ArrayList<>();
}
