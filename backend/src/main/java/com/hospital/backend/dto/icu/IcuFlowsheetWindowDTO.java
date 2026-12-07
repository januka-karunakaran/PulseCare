package com.hospital.backend.dto.icu;

import com.hospital.backend.model.IcuObservation;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IcuFlowsheetWindowDTO {
    private String encounterId;
    private String dataStatus; // COMPLETE, NO_OBSERVATIONS
    private List<IcuObservation> observations;
}
