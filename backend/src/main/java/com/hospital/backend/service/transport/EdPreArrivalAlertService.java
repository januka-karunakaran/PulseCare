package com.hospital.backend.service.transport;

import com.hospital.backend.model.transport.EdPreArrivalAlert;
import com.hospital.backend.repository.transport.EdPreArrivalAlertRepository;
import com.hospital.backend.util.PhiRedactionUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EdPreArrivalAlertService {
    private final EdPreArrivalAlertRepository alertRepository;

    public EdPreArrivalAlert sendPreAlert(String dispatchNumber, String receivingEdSite, String rawSummary) {
        EdPreArrivalAlert alert = new EdPreArrivalAlert();
        alert.setDispatchNumber(dispatchNumber);
        alert.setReceivingEdSite(receivingEdSite);
        alert.setSanitizedSummary(PhiRedactionUtil.redact(rawSummary));
        alert.setStatus("SENT");
        return alertRepository.save(alert);
    }
}
