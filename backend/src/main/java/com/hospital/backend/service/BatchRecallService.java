package com.hospital.backend.service;

import com.hospital.backend.dto.procurement.*;
import com.hospital.backend.enums.RecallStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface BatchRecallService {

    BatchRecallResponseDTO initiateRecall(InitiateRecallRequest request);

    BatchRecallResponseDTO resolveRecall(String id, String resolutionNotes);

    BatchRecallResponseDTO getRecallById(String id);

    Page<BatchRecallResponseDTO> listRecalls(RecallStatus status, Pageable pageable);

    DisposalRecordResponseDTO disposeStock(DisposeStockRequest request);
}
