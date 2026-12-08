package com.hospital.backend.service.ehr;

import com.hospital.backend.model.ehr.EhrClinicalNote;
import com.hospital.backend.repository.ehr.EhrClinicalNoteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EhrClinicalNoteServiceTest {
    @Mock
    private EhrClinicalNoteRepository noteRepository;

    @InjectMocks
    private EhrClinicalNoteService service;

    @Test
    void forcesDraftStatusAndClearsSignatureOnCreate() {
        EhrClinicalNote n = new EhrClinicalNote();
        n.setStatus("SIGNED");
        n.setSignedBy("FAKE-DOC");
        when(noteRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        EhrClinicalNote saved = service.createDraft(n);
        assertEquals("DRAFT", saved.getStatus());
        assertNull(saved.getSignedBy());
    }
}
