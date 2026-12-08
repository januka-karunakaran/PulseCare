package com.hospital.backend.service.ehr;

import com.hospital.backend.dto.ehr.EhrImagingTimelineDTO;
import org.springframework.stereotype.Service;

@Service
public class EhrImagingTimelineService {

    public EhrImagingTimelineDTO projectStudy(String accessionNumber, String reportStatus) {
        return new EhrImagingTimelineDTO(accessionNumber, reportStatus, "METADATA_ONLY_NO_PACS");
    }
}
