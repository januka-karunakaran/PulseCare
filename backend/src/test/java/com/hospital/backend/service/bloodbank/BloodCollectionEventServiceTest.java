package com.hospital.backend.service.bloodbank;

import com.hospital.backend.model.bloodbank.BloodCollectionEvent;
import com.hospital.backend.repository.bloodbank.BloodCollectionEventRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class BloodCollectionEventServiceTest {
    @Mock
    private BloodCollectionEventRepository collectionRepository;

    @InjectMocks
    private BloodCollectionEventService service;

    @Test
    void rejectsCollectionWithoutConsentAndSignature() {
        BloodCollectionEvent event = new BloodCollectionEvent();
        event.setCollectionId("COL-1");
        assertThrows(IllegalArgumentException.class, () -> service.recordCollection(event));
    }
}
