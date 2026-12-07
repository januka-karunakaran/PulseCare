package com.hospital.backend.service;

import com.hospital.backend.model.IcuCareTeamAssignment;
import com.hospital.backend.repository.IcuCareTeamRepository;
import com.hospital.backend.service.impl.IcuCareTeamServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IcuCareTeamServiceTest {

    @Mock
    private IcuCareTeamRepository repository;

    @InjectMocks
    private IcuCareTeamServiceImpl service;

    @Test
    void assignMember_defaultsToNotVerified() {
        when(repository.save(any(IcuCareTeamAssignment.class))).thenAnswer(inv -> inv.getArgument(0));
        IcuCareTeamAssignment a = service.assignMember("e1", "doc1", "INTENSIVIST", "admin");
        assertEquals("NOT_VERIFIED", a.getCredentialStatus());
    }
}
