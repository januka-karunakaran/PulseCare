package com.hospital.backend.service.ehr;

import com.hospital.backend.model.ehr.EhrAllergyRecord;
import com.hospital.backend.repository.ehr.EhrAllergyRecordRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EhrAllergyServiceTest {
    @Mock
    private EhrAllergyRecordRepository repository;

    @InjectMocks
    private EhrAllergyService service;

    @Test
    void preservesUnknownCertaintyWhenBlank() {
        EhrAllergyRecord r = new EhrAllergyRecord();
        r.setCertaintyStatus("");
        when(repository.save(any())).thenAnswer(i -> i.getArgument(0));
        assertEquals("UNKNOWN", service.recordAllergy(r).getCertaintyStatus());
    }
}
