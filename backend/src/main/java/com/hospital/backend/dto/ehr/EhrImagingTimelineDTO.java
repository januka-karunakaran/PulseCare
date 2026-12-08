package com.hospital.backend.dto.ehr;

public record EhrImagingTimelineDTO(
    String accessionNumber,
    String reportStatus,
    String viewerMode
) {}
