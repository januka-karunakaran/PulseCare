package com.hospital.backend.dto.radiology;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImagingViewerMetadataDTO {
    private String accessionNumber;
    private String studyInstanceUid;
    private String viewerMode; // METADATA_ONLY_NO_PACS
    private int seriesCount;
    private int sopInstanceCount;
}
