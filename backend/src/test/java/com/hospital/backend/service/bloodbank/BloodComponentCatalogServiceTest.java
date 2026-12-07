package com.hospital.backend.service.bloodbank;

import com.hospital.backend.model.bloodbank.BloodComponentCatalog;
import com.hospital.backend.repository.bloodbank.BloodComponentCatalogRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class BloodComponentCatalogServiceTest {
    @Mock
    private BloodComponentCatalogRepository catalogRepository;

    @InjectMocks
    private BloodComponentCatalogService service;

    @Test
    void blocksActivationWithoutApprovedPolicy() {
        BloodComponentCatalog component = new BloodComponentCatalog();
        component.setComponentCode("RBC-LEUKO");
        component.setActive(true);
        component.setPolicyApproved(false);

        assertThrows(IllegalStateException.class, () -> service.createComponent(component));
    }
}
