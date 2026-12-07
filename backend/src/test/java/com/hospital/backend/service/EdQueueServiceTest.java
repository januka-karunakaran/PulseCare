package com.hospital.backend.service;

import com.hospital.backend.dto.ed.EdQueueItemDTO;
import com.hospital.backend.enums.EdVisitStatus;
import com.hospital.backend.model.EdVisit;
import com.hospital.backend.repository.EdVisitRepository;
import com.hospital.backend.service.impl.EdQueueServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EdQueueServiceTest {

    @Mock
    private EdVisitRepository edVisitRepository;

    @InjectMocks
    private EdQueueServiceImpl service;

    @Test
    void getMinimalQueue_returnsMinimalIdentifiersWithoutPhi() {
        EdVisit v = EdVisit.builder().visitNumber("ED-1").siteId("MAIN").patientId("p-secret").status(EdVisitStatus.AWAITING_TRIAGE).build();
        when(edVisitRepository.findAll(PageRequest.of(0, 20))).thenReturn(new PageImpl<>(List.of(v)));

        Page<EdQueueItemDTO> page = service.getMinimalQueue(PageRequest.of(0, 20));
        assertEquals(1, page.getTotalElements());
        assertEquals("ED-1", page.getContent().get(0).getVisitNumber());
    }
}
