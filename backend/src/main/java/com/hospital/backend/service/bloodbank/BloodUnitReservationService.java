package com.hospital.backend.service.bloodbank;

import com.hospital.backend.model.bloodbank.BloodUnitReservation;
import com.hospital.backend.repository.bloodbank.BloodUnitReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BloodUnitReservationService {
    private final BloodUnitReservationRepository reservationRepository;
    private final BloodUnitAtomicService atomicService;

    public BloodUnitReservation reserve(String unitBarcode, String requestNumber, String patientId, String reservedBy) {
        atomicService.reserveAtomically(unitBarcode, patientId);
        BloodUnitReservation res = new BloodUnitReservation();
        res.setUnitBarcode(unitBarcode);
        res.setRequestNumber(requestNumber);
        res.setPatientId(patientId);
        res.setReservedBy(reservedBy);
        res.setActive(true);
        return reservationRepository.save(res);
    }
}
