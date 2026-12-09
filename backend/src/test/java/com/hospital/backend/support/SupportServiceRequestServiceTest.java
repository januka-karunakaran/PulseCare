package com.hospital.backend.support;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.support.SupportServiceRequest;
import com.hospital.backend.repository.support.SupportServiceRequestRepository;
import com.hospital.backend.service.support.SupportServiceRequestService;
import org.junit.jupiter.api.Test;

class SupportServiceRequestServiceTest {

    @Test
    void submitsSupportRequestAsOpen() {
        SupportServiceRequestRepository repo = mock(SupportServiceRequestRepository.class);
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        SupportServiceRequestService service = new SupportServiceRequestService(repo);
        assertEquals("OPEN", service.submit(SupportServiceRequest.builder().category("FACILITIES").build()).getStatus());
    }
}
