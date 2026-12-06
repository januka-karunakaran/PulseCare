package com.hospital.backend.service;

import com.hospital.backend.dto.ed.EdQueueItemDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EdQueueService {
    Page<EdQueueItemDTO> getMinimalQueue(Pageable pageable);
}
