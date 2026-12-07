package com.hospital.backend.service.bloodbank;

import com.hospital.backend.model.bloodbank.BloodTransportCustody;
import com.hospital.backend.repository.bloodbank.BloodTransportCustodyRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BloodTransportCustodyServiceTest {
    @Mock
    private BloodTransportCustodyRepository custodyRepository;

    @InjectMocks
    private BloodTransportCustodyService service;

    @Test
    void enforcesManualNotLiveTransportProvenance() {
        BloodTransportCustody c = new BloodTransportCustody();
        c.setUnitBarcode("U-1");
        c.setTransportConditionProvenance("LIVE_SENSOR");
        when(custodyRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        BloodTransportCustody saved = service.dispatch(c);
        assertEquals("MANUAL_NOT_LIVE", saved.getTransportConditionProvenance());
    }
}
