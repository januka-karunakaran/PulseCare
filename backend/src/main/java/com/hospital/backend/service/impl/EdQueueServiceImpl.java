package com.hospital.backend.service.impl;

import com.hospital.backend.dto.ed.EdQueueItemDTO;
import com.hospital.backend.repository.EdVisitRepository;
import com.hospital.backend.service.EdQueueService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EdQueueServiceImpl implements EdQueueService {

    private final EdVisitRepository edVisitRepository;

    @Override
    public Page<EdQueueItemDTO> getMinimalQueue(Pageable pageable) {
        return edVisitRepository.findAll(pageable).map(v -> EdQueueItemDTO.builder()
                .visitNumber(v.getVisitNumber())
                .siteId(v.getSiteId())
                .status(v.getStatus())
                .createdAt(v.getCreatedAt())
                .build());
    }
}
