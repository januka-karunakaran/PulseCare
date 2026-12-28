package com.hospital.backend.service.medsafety;

import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.model.medsafety.StructuredDoseOrder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Set;

@Component
public class DoseFrequencyValidator {

    private static final Set<String> ALLOWED_UNITS = Set.of("MG", "MCG", "G", "ML", "IU", "UNITS");

    public void validate(StructuredDoseOrder order) {
        if (order == null || order.getMedication() == null) {
            throw new BadRequestException("Medication identity and structured dose order are required");
        }
        if (order.getDoseAmount() == null || order.getDoseAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Dose amount must be strictly greater than zero");
        }
        if (order.getDoseUnit() == null || !ALLOWED_UNITS.contains(order.getDoseUnit().trim().toUpperCase())) {
            throw new BadRequestException("Unsupported or missing dose unit");
        }
        if (order.getRoute() == null || order.getRoute().isBlank()) {
            throw new BadRequestException("Administration route is required");
        }
        if (order.getFrequency() == null || order.getFrequency().isBlank()) {
            throw new BadRequestException("Dosing frequency is required");
        }
        if (order.getDurationDays() != null && order.getDurationDays() <= 0) {
            throw new BadRequestException("Duration in days must be positive when specified");
        }
        if ("STAT".equalsIgnoreCase(order.getFrequency().trim())
                && order.getDurationDays() != null && order.getDurationDays() > 1) {
            throw new BadRequestException("Contradictory order: STAT frequency cannot have duration > 1 day");
        }
    }
}
