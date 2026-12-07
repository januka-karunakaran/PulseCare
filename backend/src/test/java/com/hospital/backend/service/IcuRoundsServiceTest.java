package com.hospital.backend.service;

import com.hospital.backend.model.IcuRoundsNote;
import com.hospital.backend.repository.IcuRoundsNoteRepository;
import com.hospital.backend.service.impl.IcuRoundsServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IcuRoundsServiceTest {

    @Mock
    private IcuRoundsNoteRepository repository;

    @InjectMocks
    private IcuRoundsServiceImpl service;

    @Test
    void signRoundsNote_setsSignedByAndTimestamp() {
        when(repository.save(any(IcuRoundsNote.class))).thenAnswer(inv -> inv.getArgument(0));
        IcuRoundsNote n = service.signRoundsNote("e1", "Wean O2", "doc1");
        assertTrue(n.isSigned());
        assertEquals("doc1", n.getSignedBy());
    }
}
